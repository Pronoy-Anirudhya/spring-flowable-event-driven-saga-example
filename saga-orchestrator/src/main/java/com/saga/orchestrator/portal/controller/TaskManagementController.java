package com.saga.orchestrator.portal.controller;

import com.saga.orchestrator.portal.dto.TaskDto;
import com.saga.orchestrator.portal.dto.form.TaskFormDataDto;
import com.saga.orchestrator.portal.service.TaskManagementService;
import org.flowable.engine.FormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portal/tasks")
public class TaskManagementController {

    @Autowired
    private TaskManagementService taskManagementService;

    @Autowired
    private FormService formService;

    @GetMapping
    public ResponseEntity<List<TaskDto>> getUserTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<TaskDto> tasks = taskManagementService.getUserTasks(page, size);
        return ResponseEntity.ok(tasks);
    }

    @PostMapping("/{taskId}/complete")
    public ResponseEntity<Void> completeTask(@PathVariable String taskId, @RequestBody Map<String, Object> variables) {
        taskManagementService.completeTask(taskId, variables);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{taskId}/form")
    public ResponseEntity<TaskFormDataDto> getTaskForm(@PathVariable String taskId) {
        TaskFormDataDto formData = taskManagementService.getTaskFormData(taskId);
        return ResponseEntity.ok(formData);
    }
}