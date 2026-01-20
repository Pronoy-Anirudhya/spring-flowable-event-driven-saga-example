package com.saga.orchestrator.portal.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class JobDto {
    private String id;
    private String processInstanceId;
    private String executionId;
    private String processDefinitionId;
    private String retries;
    private String exceptionMessage;
    private String jobHandlerType;
    private String jobHandlerConfiguration;
    private LocalDateTime createTime;
    private LocalDateTime dueDate;
    private String category;
    private String tenantId;
    private Boolean exclusive;
    private Integer priority;
    private String elementId;
    private String elementName;
    private String eventType;
    private String eventName;
}