package com.saga.orchestrator.portal.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class SearchRequestDto {
    private String businessKey;
    private LocalDateTime startDateFrom;
    private LocalDateTime startDateTo;
    private Map<String, Object> variables;
    private String processDefinitionKey;
    private Integer page;
    private Integer size;
}