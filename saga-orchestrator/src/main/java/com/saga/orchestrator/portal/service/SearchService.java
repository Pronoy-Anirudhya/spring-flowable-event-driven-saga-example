package com.saga.orchestrator.portal.service;

import com.saga.orchestrator.portal.dto.ProcessInstanceDto;
import com.saga.orchestrator.portal.dto.SearchRequestDto;
import com.saga.orchestrator.portal.util.FlowableEntityConverter;
import org.flowable.engine.HistoryService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.history.HistoricProcessInstanceQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class SearchService {

    @Autowired
    private HistoryService historyService;

    public List<ProcessInstanceDto> searchProcessInstances(SearchRequestDto searchRequest) {
        HistoricProcessInstanceQuery query = historyService.createHistoricProcessInstanceQuery();

        // Apply filters based on search request
        if (searchRequest.getBusinessKey() != null && !searchRequest.getBusinessKey().isEmpty()) {
            query.processInstanceBusinessKey(searchRequest.getBusinessKey());
        }

        if (searchRequest.getProcessDefinitionKey() != null && !searchRequest.getProcessDefinitionKey().isEmpty()) {
            query.processDefinitionKey(searchRequest.getProcessDefinitionKey());
        }

        if (searchRequest.getStartDateFrom() != null) {
            Date fromDate = Date.from(searchRequest.getStartDateFrom().atZone(ZoneId.systemDefault()).toInstant());
            query.startedAfter(fromDate);
        }

        if (searchRequest.getStartDateTo() != null) {
            Date toDate = Date.from(searchRequest.getStartDateTo().atZone(ZoneId.systemDefault()).toInstant());
            query.startedBefore(toDate);
        }

        // Apply variable filters if any
        if (searchRequest.getVariables() != null && !searchRequest.getVariables().isEmpty()) {
            for (Map.Entry<String, Object> entry : searchRequest.getVariables().entrySet()) {
                query.variableValueEquals(entry.getKey(), entry.getValue());
            }
        }

        // Apply pagination
        int page = searchRequest.getPage() != null ? searchRequest.getPage() : 0;
        int size = searchRequest.getSize() != null ? searchRequest.getSize() : 10;

        List<HistoricProcessInstance> instances = query.listPage(page * size, size);
        return convertToProcessInstanceDtoList(instances);
    }

    private List<ProcessInstanceDto> convertToProcessInstanceDtoList(List<HistoricProcessInstance> historicInstances) {
        return historicInstances.stream()
                .map(this::convertToProcessInstanceDto)
                .toList();
    }

    private ProcessInstanceDto convertToProcessInstanceDto(HistoricProcessInstance historicInstance) {
        ProcessInstanceDto dto = new ProcessInstanceDto();
        dto.setId(historicInstance.getId());
        dto.setName(historicInstance.getName());
        dto.setBusinessKey(historicInstance.getBusinessKey());
        dto.setProcessDefinitionId(historicInstance.getProcessDefinitionId());
        dto.setProcessDefinitionKey(historicInstance.getProcessDefinitionKey());
        // activityId is not available in HistoricProcessInstance, so we'll skip it
        dto.setEnded(historicInstance.getEndTime() != null);
        dto.setStarted(true); // Historic instances are always started
        dto.setTenantId(historicInstance.getTenantId());
        
        if (historicInstance.getStartTime() != null) {
            dto.setStartTime(historicInstance.getStartTime().toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime());
        }
        
        if (historicInstance.getEndTime() != null) {
            dto.setEndTime(historicInstance.getEndTime().toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime());
        }
        
        dto.setStartUserId(historicInstance.getStartUserId());

        return dto;
    }
}