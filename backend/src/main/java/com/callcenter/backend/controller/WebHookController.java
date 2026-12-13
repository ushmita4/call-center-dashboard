
package com.callcenter.backend.controller;

import com.callcenter.backend.dto.WebHookEvent;
import com.callcenter.backend.entity.CallEvent;
import com.callcenter.backend.repository.CallEventRepository;
import com.callcenter.backend.security.SignatureValidator;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/webhooks")
public class WebHookController {

    private final SignatureValidator signatureValidator;
    private final CallEventRepository callEventRepository;
    private final ObjectMapper objectMapper;

    private static final Set<String> SUPPORTED_EVENTS = Set.of(
            "call.queued",
            "call.ringing",
            "call.answered",
            "call.ended",
            "agent.status_changed"
    );

    public WebHookController(
            SignatureValidator signatureValidator,
            CallEventRepository callEventRepository,
            ObjectMapper objectMapper) {

        this.signatureValidator = signatureValidator;
        this.callEventRepository = callEventRepository;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/calls")
    public ResponseEntity<String> receiveEvent(
            @RequestHeader(value = "X-Signature", required = false)
            String signature,
            @RequestBody byte[] rawBody) {

        // 1. Verify the signature before parsing JSON.
        if (!signatureValidator.isValid(rawBody, signature)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid signature");
        }

        // 2. Parse the incoming JSON.
        WebHookEvent event;

        try {
            event = objectMapper.readValue(rawBody, WebHookEvent.class);
        } catch (JacksonException e) {
            return ResponseEntity.badRequest().body("Invalid JSON");
        }

        // 3. Validate common required fields.
        if (event.getEventId() == null || event.getEventId().isBlank()
                || event.getRunId() == null || event.getRunId().isBlank()
                || event.getType() == null || event.getType().isBlank()
                || event.getOccurredAt() == null) {

            return ResponseEntity.badRequest()
                    .body("Missing required event fields");
        }

        // 4. Ignore unsupported event types.
        if (!SUPPORTED_EVENTS.contains(event.getType())) {
            return ResponseEntity.ok("Unknown event ignored");
        }

        // 5. Validate event-specific fields.
        if (!isValidEvent(event)) {
            return ResponseEntity.badRequest()
                    .body("Invalid event fields");
        }

        // 6. Ignore duplicate events.
        if (callEventRepository.existsByEventId(event.getEventId())) {
            return ResponseEntity.ok("Duplicate event ignored");
        }

        // 7. Convert the DTO into a database entity.
        CallEvent callEvent = new CallEvent();

        callEvent.setEventId(event.getEventId());
        callEvent.setRunId(event.getRunId());
        callEvent.setType(event.getType());
        callEvent.setOccurredAt(event.getOccurredAt());
        callEvent.setCallId(event.getCallId());
        callEvent.setAgentId(event.getAgentId());

        try {
            Map<String, Object> data = event.getData();

            callEvent.setDataJson(
                    data == null
                            ? null
                            : objectMapper.writeValueAsString(data)
            );

        } catch (JacksonException e) {
            return ResponseEntity.badRequest()
                    .body("Invalid event data");
        }

        callEventRepository.save(callEvent);

        return ResponseEntity.ok("Event received");
    }

    private boolean isValidEvent(WebHookEvent event) {

        String type = event.getType();
        String callId = event.getCallId();
        String agentId = event.getAgentId();
        Map<String, Object> data = event.getData();

        switch (type) {

            case "call.queued":
            case "call.ringing":
                return callId != null && !callId.isBlank();

            case "call.answered":
                return callId != null && !callId.isBlank()
                        && agentId != null && !agentId.isBlank();

            case "call.ended":
                return callId != null && !callId.isBlank()
                        && data != null
                        && ("completed".equals(data.get("reason"))
                        || "abandoned".equals(data.get("reason")));

            case "agent.status_changed":
                return agentId != null && !agentId.isBlank()
                        && data != null
                        && Set.of("available", "on_call", "break", "offline")
                        .contains(data.get("status"));

            default:
                return false;
        }
    }
}
