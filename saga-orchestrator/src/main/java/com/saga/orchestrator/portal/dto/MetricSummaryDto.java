package com.saga.orchestrator.portal.dto;

import lombok.Data;

@Data
public class MetricSummaryDto {
    private Long activeInstances;
    private Long completedToday;
    private Long openTasks;
}