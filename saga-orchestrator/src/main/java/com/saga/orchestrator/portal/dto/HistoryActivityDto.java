package com.saga.orchestrator.portal.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HistoryActivityDto {
    private String id;
    private String activityId;
    private String activityName;
    private String activityType;
    private String processDefinitionId;
    private String processInstanceId;
    private String executionId;
    private String taskId;
    private String calledProcessInstanceId;
    private String assignee;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long durationInMillis;
    private String tenantId;
}