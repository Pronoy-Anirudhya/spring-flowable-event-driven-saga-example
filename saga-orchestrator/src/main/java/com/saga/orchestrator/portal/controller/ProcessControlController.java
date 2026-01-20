package com.saga.orchestrator.portal.controller;

import com.saga.orchestrator.portal.dto.HistoryActivityDto;
import com.saga.orchestrator.portal.dto.ProcessDefinitionDto;
import com.saga.orchestrator.portal.service.ProcessControlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portal")
public class ProcessControlController {

    @Autowired
    private ProcessControlService processControlService;

    @GetMapping("/process-definitions")
    public ResponseEntity<List<ProcessDefinitionDto>> getProcessDefinitions() {
        List<ProcessDefinitionDto> definitions = processControlService.getLatestProcessDefinitions();
        return ResponseEntity.ok(definitions);
    }

    @PostMapping("/process-instances/start")
    public ResponseEntity<String> startProcessInstance(@RequestParam String processDefinitionKey, @RequestBody(required = false) Map<String, Object> variables) {
        String processInstanceId = processControlService.startProcessInstanceByKey(processDefinitionKey, variables);
        return ResponseEntity.ok(processInstanceId);
    }

    @GetMapping("/history/process-instances/{id}")
    public ResponseEntity<List<HistoryActivityDto>> getProcessInstanceHistory(@PathVariable String id) {
        List<HistoryActivityDto> history = processControlService.getProcessInstanceHistory(id);
        return ResponseEntity.ok(history);
    }
}