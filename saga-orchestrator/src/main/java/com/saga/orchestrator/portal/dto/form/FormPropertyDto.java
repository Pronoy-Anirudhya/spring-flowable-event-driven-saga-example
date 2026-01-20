package com.saga.orchestrator.portal.dto.form;

import lombok.Data;

@Data
public class FormPropertyDto {
    private String id;
    private String name;
    private String type;
    private String value;
    private Boolean readable;
    private Boolean writable;
    private Boolean required;
    private String variableName;
    private String expression;
    private String datePattern;
    private String defaultValue;
}