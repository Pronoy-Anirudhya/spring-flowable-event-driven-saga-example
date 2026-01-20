package com.saga.orchestrator.portal.dto;

import lombok.Data;

@Data
public class BottleneckMetricDto {
    private String taskName;
    private Double avgDurationInDays;
    private Long executionCount;
}