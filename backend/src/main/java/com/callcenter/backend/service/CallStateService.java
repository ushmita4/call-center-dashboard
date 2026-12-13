
package com.callcenter.backend.service;

import com.callcenter.backend.entity.CallEvent;
import com.callcenter.backend.model.CallState;
import com.callcenter.backend.model.CallStats;
import com.callcenter.backend.repository.CallEventRepository;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CallStateService {

    private final CallEventRepository callEventRepository;
    private final ObjectMapper objectMapper;

    public CallStateService(
            CallEventRepository callEventRepository,
            ObjectMapper objectMapper) {

        this.callEventRepository = callEventRepository;
        this.objectMapper = objectMapper;
    }

    public List<CallEvent> getEventsForRun(String runId) {
        return callEventRepository
                .findByRunIdOrderByOccurredAtAscIdAsc(runId);
    }

    public Map<String, CallState> getCallStatesForRun(String runId) {

        List<CallEvent> events = getEventsForRun(runId);

        Map<String, CallState> callStates = new LinkedHashMap<>();

        for (CallEvent event : events) {

            String callId = event.getCallId();

            if (callId == null || callId.isBlank()) {
                continue;
            }

            CallState callState = callStates.computeIfAbsent(
                    callId,
                    id -> {
                        CallState state = new CallState();
                        state.setCallId(id);
                        return state;
                    }
            );

            JsonNode data = readEventData(event.getDataJson());

            switch (event.getType()) {

                case "call.queued":
                    callState.setQueuedAt(event.getOccurredAt());

                    if (data != null) {
                        callState.setFrom(data.path("from").asText(null));
                        callState.setQueue(data.path("queue").asText(null));
                    }
                    break;

                case "call.answered":
                    callState.setAnsweredAt(event.getOccurredAt());
                    callState.setAgentId(event.getAgentId());
                    break;

                case "call.ended":
                    callState.setEndedAt(event.getOccurredAt());

                    if (data != null) {
                        callState.setEndReason(
                                data.path("reason").asText(null)
                        );
                    }
                    break;

                default:
                    break;
            }
        }

        return callStates;
    }

    public CallStats calculateStats(String runId) {

        Map<String, CallState> calls = getCallStatesForRun(runId);

        int totalCalls = calls.size();
        int answered = 0;
        int abandoned = 0;
        int inProgress = 0;
        int waiting = 0;

        double totalWaitSeconds = 0;
        int callsWithWaitTime = 0;
        int slaMet = 0;

        for (CallState call : calls.values()) {

            boolean wasAnswered = call.getAnsweredAt() != null;
            boolean wasEnded = call.getEndedAt() != null;

            if (wasAnswered) {
                answered++;

                if (!wasEnded) {
                    inProgress++;
                }

                if (call.getQueuedAt() != null) {
                    double waitSeconds = Duration.between(
                            call.getQueuedAt(),
                            call.getAnsweredAt()
                    ).toMillis() / 1000.0;

                    totalWaitSeconds += waitSeconds;
                    callsWithWaitTime++;

                    if (waitSeconds <= 20) {
                        slaMet++;
                    }
                }

            } else if (wasEnded
                    && "abandoned".equals(call.getEndReason())) {
                abandoned++;

            } else if (!wasEnded) {
                waiting++;
            }
        }

        double averageWait = callsWithWaitTime == 0
                ? 0
                : totalWaitSeconds / callsWithWaitTime;

        int slaDenominator = answered + abandoned;

        double slaPercent = slaDenominator == 0
                ? 0
                : (slaMet * 100.0) / slaDenominator;

        CallStats stats = new CallStats();

        stats.setTotalCalls(totalCalls);
        stats.setAnswered(answered);
        stats.setAbandoned(abandoned);
        stats.setInProgress(inProgress);
        stats.setWaiting(waiting);
        stats.setAvgWaitSeconds(roundToOneDecimal(averageWait));
        stats.setSlaPercent(roundToOneDecimal(slaPercent));
        stats.setAgents(calculateAgentStatuses(runId));

        return stats;
    }

    private Map<String, Integer> calculateAgentStatuses(String runId) {

        List<CallEvent> events = getEventsForRun(runId);

        Map<String, String> latestStatus = new LinkedHashMap<>();

        for (CallEvent event : events) {

            if (!"agent.status_changed".equals(event.getType())) {
                continue;
            }

            String agentId = event.getAgentId();

            if (agentId == null || agentId.isBlank()) {
                continue;
            }

            JsonNode data = readEventData(event.getDataJson());

            if (data != null) {
                String status = data.path("status").asText(null);

                if (status != null) {
                    latestStatus.put(agentId, status);
                }
            }
        }

        Map<String, Integer> counts = new LinkedHashMap<>();

        counts.put("available", 0);
        counts.put("on_call", 0);
        counts.put("break", 0);
        counts.put("offline", 0);

        for (String status : latestStatus.values()) {
            if (counts.containsKey(status)) {
                counts.put(status, counts.get(status) + 1);
            }
        }

        return counts;
    }

    private double roundToOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private JsonNode readEventData(String dataJson) {

        if (dataJson == null || dataJson.isBlank()) {
            return null;
        }

        try {
            return objectMapper.readTree(dataJson);
        } catch (JacksonException e) {
            throw new IllegalStateException(
                    "Could not read stored event data", e
            );
        }
    }
}
