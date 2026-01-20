package com.saga.orchestrator.portal.dto;

import lombok.Data;

@Data
public class ProcessDefinitionDto {
    private String id;
    private String name;
    private String key;
    private String description;
    private Integer version;
    private String category;
    private String resourceName;
    private String deploymentId;
    private String diagramResourceName;
    private Boolean suspended;
    private String tenantId;
}