package com.callcenter.backend.model;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public class CallStats {

    @JsonProperty("total_calls")
    private int totalCalls;

    private int answered;
    private int abandoned;

    @JsonProperty("in_progress")
    private int inProgress;

    private int waiting;

    @JsonProperty("avg_wait_seconds")
    private double avgWaitSeconds;

    @JsonProperty("sla_percent")
    private double slaPercent;

    private Map<String, Integer> agents;

    public int getTotalCalls() { return totalCalls; }
    public void setTotalCalls(int totalCalls) { this.totalCalls = totalCalls; }

    public int getAnswered() { return answered; }
    public void setAnswered(int answered) { this.answered = answered; }

    public int getAbandoned() { return abandoned; }
    public void setAbandoned(int abandoned) { this.abandoned = abandoned; }

    public int getInProgress() { return inProgress; }
    public void setInProgress(int inProgress) { this.inProgress = inProgress; }

    public int getWaiting() { return waiting; }
    public void setWaiting(int waiting) { this.waiting = waiting; }

    public double getAvgWaitSeconds() { return avgWaitSeconds; }
    public void setAvgWaitSeconds(double avgWaitSeconds) {
        this.avgWaitSeconds = avgWaitSeconds;
    }

    public double getSlaPercent() { return slaPercent; }
    public void setSlaPercent(double slaPercent) {
        this.slaPercent = slaPercent;
    }

    public Map<String, Integer> getAgents() { return agents; }
    public void setAgents(Map<String, Integer> agents) {
        this.agents = agents;
    }
}
