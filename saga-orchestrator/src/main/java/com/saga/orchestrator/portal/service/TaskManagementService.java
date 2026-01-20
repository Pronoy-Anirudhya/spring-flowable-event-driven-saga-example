package com.saga.orchestrator.portal.service;

import com.saga.orchestrator.portal.dto.TaskDto;
import com.saga.orchestrator.portal.dto.form.FormPropertyDto;
import com.saga.orchestrator.portal.dto.form.TaskFormDataDto;
import com.saga.orchestrator.portal.security.UserContextHolder;
import com.saga.orchestrator.portal.util.FlowableEntityConverter;
import org.flowable.engine.FormService;
import org.flowable.engine.TaskService;
import org.flowable.engine.form.FormProperty;
import org.flowable.engine.form.TaskFormData;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TaskManagementService {

    @Autowired
    private TaskService taskService;

    @Autowired
    private FormService formService;

    public List<TaskDto> getUserTasks(int page, int size) {
        String userId = UserContextHolder.getCurrentUserId();

        TaskQuery query = taskService.createTaskQuery()
                .or()
                    .taskAssignee(userId)
                    .taskCandidateUser(userId)
                .endOr()
                .orderByTaskCreateTime()
                .desc();

        List<Task> tasks = query.listPage(page * size, size);
        return FlowableEntityConverter.convertToTaskDtoList(tasks);
    }

    public void completeTask(String taskId, Map<String, Object> variables) {
        String userId = UserContextHolder.getCurrentUserId();

        // Verify that the user is authorized to complete this task
        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .or()
                    .taskAssignee(userId)
                    .taskCandidateUser(userId)
                .endOr()
                .singleResult();

        if (task == null) {
            throw new RuntimeException("Task not found or user not authorized to complete task: " + taskId);
        }

        if (variables == null) {
            variables = new HashMap<>();
        }

        taskService.complete(taskId, variables);
    }

    public TaskFormDataDto getTaskFormData(String taskId) {
        String userId = UserContextHolder.getCurrentUserId();

        // Verify that the user is authorized to access this task
        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .or()
                    .taskAssignee(userId)
                    .taskCandidateUser(userId)
                .endOr()
                .singleResult();

        if (task == null) {
            throw new RuntimeException("Task not found or user not authorized to access task: " + taskId);
        }

        TaskFormData taskFormData = formService.getTaskFormData(taskId);
        
        TaskFormDataDto dto = new TaskFormDataDto();
        dto.setTaskId(task.getId()); // Use task ID instead of form data ID
        dto.setProcessDefinitionId(task.getProcessDefinitionId());
        dto.setProcessInstanceId(task.getProcessInstanceId());
        dto.setFormKey(taskFormData.getFormKey());
        // Deployment ID is not available in TaskFormData, so we'll skip it for now
        
        // Convert form properties
        if (taskFormData.getFormProperties() != null) {
            List<FormPropertyDto> formPropertyDtos = taskFormData.getFormProperties().stream()
                    .map(this::convertToFormPropertyDto)
                    .collect(Collectors.toList());
            dto.setFormProperties(formPropertyDtos);
        } else {
            dto.setFormProperties(new ArrayList<>());
        }
        
        return dto;
    }
    
    private FormPropertyDto convertToFormPropertyDto(FormProperty formProperty) {
        FormPropertyDto dto = new FormPropertyDto();
        dto.setId(formProperty.getId());
        dto.setName(formProperty.getName());
        dto.setType(formProperty.getType() != null ? formProperty.getType().getName() : null);
        dto.setValue(formProperty.getValue());
        dto.setReadable(formProperty.isReadable());
        dto.setWritable(formProperty.isWritable());
        dto.setRequired(formProperty.isRequired());
        // Some methods might not be available in this version of Flowable
        // Skip the ones that cause compilation errors
        
        return dto;
    }
}