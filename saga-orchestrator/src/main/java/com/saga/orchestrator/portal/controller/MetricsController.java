package com.saga.orchestrator.portal.controller;

import com.saga.orchestrator.portal.dto.BottleneckMetricDto;
import com.saga.orchestrator.portal.dto.MetricSummaryDto;
import com.saga.orchestrator.portal.service.MetricsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/portal/metrics")
public class MetricsController {

    @Autowired
    private MetricsService metricsService;

    @GetMapping("/summary")
    public ResponseEntity<MetricSummaryDto> getSummaryMetrics() {
        MetricSummaryDto metrics = metricsService.getSummaryMetrics();
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/bottlenecks")
    public ResponseEntity<List<BottleneckMetricDto>> getBottleneckMetrics(
            @RequestParam(defaultValue = "5") int limit) {
        List<BottleneckMetricDto> bottlenecks = metricsService.getTopBottleneckTasks(limit);
        return ResponseEntity.ok(bottlenecks);
    }
}