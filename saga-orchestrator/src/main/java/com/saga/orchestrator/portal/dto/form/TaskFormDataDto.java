package com.saga.orchestrator.portal.dto.form;

import lombok.Data;
import java.util.List;

@Data
public class TaskFormDataDto {
    private String taskId;
    private String processDefinitionId;
    private String processInstanceId;
    private String formKey;
    private List<FormPropertyDto> formProperties;
    private String deploymentId;
}