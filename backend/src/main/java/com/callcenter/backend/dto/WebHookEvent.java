
package com.callcenter.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.Map;

public class WebHookEvent {

    @JsonProperty("event_id")
    private String eventId;

    @JsonProperty("run_id")
    private String runId;

    private String type;

    @JsonProperty("occurred_at")
    private Instant occurredAt;

    @JsonProperty("call_id")
    private String callId;

    @JsonProperty("agent_id")
    private String agentId;

    private Map<String, Object> data;

    public String getEventId() {
        return eventId;
    }

    public String getRunId() {
        return runId;
    }

    public String getType() {
        return type;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String getCallId() {
        return callId;
    }

    public String getAgentId() {
        return agentId;
    }

    public Map<String, Object> getData() {
        return data;
    }
}
