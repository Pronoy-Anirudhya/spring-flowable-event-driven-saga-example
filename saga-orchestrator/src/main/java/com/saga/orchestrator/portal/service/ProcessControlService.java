package com.saga.orchestrator.portal.service;

import com.saga.orchestrator.portal.dto.HistoryActivityDto;
import com.saga.orchestrator.portal.dto.ProcessDefinitionDto;
import com.saga.orchestrator.portal.dto.ProcessInstanceDto;
import com.saga.orchestrator.portal.util.FlowableEntityConverter;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class ProcessControlService {

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private HistoryService historyService;

    public List<ProcessDefinitionDto> getLatestProcessDefinitions() {
        List<ProcessDefinition> processDefinitions = repositoryService.createProcessDefinitionQuery()
                .latestVersion()
                .orderByProcessDefinitionName()
                .asc()
                .list();

        return FlowableEntityConverter.convertToProcessDefinitionDtoList(processDefinitions);
    }

    public String startProcessInstanceByKey(String processDefinitionKey, Map<String, Object> variables) {
        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(processDefinitionKey, variables);
        return processInstance.getId();
    }

    public List<HistoryActivityDto> getProcessInstanceHistory(String processInstanceId) {
        List<HistoricActivityInstance> historicActivities = historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(processInstanceId)
                .orderByHistoricActivityInstanceStartTime()
                .asc()
                .list();

        return FlowableEntityConverter.convertToHistoryActivityDtoList(historicActivities);
    }
}