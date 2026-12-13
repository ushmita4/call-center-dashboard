
package com.callcenter.backend.controller;

import com.callcenter.backend.model.CallStats;
import com.callcenter.backend.service.CallStateService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StatsController {

    private final CallStateService callStateService;

    public StatsController(CallStateService callStateService) {
        this.callStateService = callStateService;
    }

    @GetMapping("/stats")
    public CallStats getStats(@RequestParam("run_id") String runId) {
        return callStateService.calculateStats(runId);
    }
}
