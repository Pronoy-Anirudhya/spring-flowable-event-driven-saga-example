package com.saga.orchestrator.portal.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProcessInstanceDto {
    private String id;
    private String name;
    private String businessKey;
    private String processDefinitionId;
    private String processDefinitionKey;
    private String activityId;
    private Boolean suspended;
    private Boolean ended;
    private Boolean started;
    private String tenantId;
    private LocalDateTime startTime;
    private String startUserId;
    private LocalDateTime endTime;
}