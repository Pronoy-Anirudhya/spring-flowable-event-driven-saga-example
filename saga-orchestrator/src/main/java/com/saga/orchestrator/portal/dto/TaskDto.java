package com.saga.orchestrator.portal.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskDto {
    private String id;
    private String name;
    private String description;
    private String assignee;
    private String owner;
    private String processInstanceId;
    private String processDefinitionId;
    private String executionId;
    private String taskDefinitionKey;
    private LocalDateTime createTime;
    private LocalDateTime dueDate;
    private Integer priority;
    private String category;
    private String formKey;
    private Boolean suspended;
    private String tenantId;
}