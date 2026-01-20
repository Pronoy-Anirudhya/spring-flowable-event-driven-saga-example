package com.saga.orchestrator.portal.util;

import com.saga.orchestrator.portal.dto.*;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.job.api.Job;
import org.flowable.task.api.Task;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ProcessInstance;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

public class FlowableEntityConverter {

    public static TaskDto convertToTaskDto(Task task) {
        if (task == null) {
            return null;
        }

        TaskDto dto = new TaskDto();
        dto.setId(task.getId());
        dto.setName(task.getName());
        dto.setDescription(task.getDescription());
        dto.setAssignee(task.getAssignee());
        dto.setOwner(task.getOwner());
        dto.setProcessInstanceId(task.getProcessInstanceId());
        dto.setProcessDefinitionId(task.getProcessDefinitionId());
        dto.setExecutionId(task.getExecutionId());
        dto.setTaskDefinitionKey(task.getTaskDefinitionKey());
        
        if (task.getCreateTime() != null) {
            dto.setCreateTime(convertToLocalDateTime(task.getCreateTime()));
        }
        
        if (task.getDueDate() != null) {
            dto.setDueDate(convertToLocalDateTime(task.getDueDate()));
        }
        
        dto.setPriority(task.getPriority());
        dto.setCategory(task.getCategory());
        dto.setFormKey(task.getFormKey());
        dto.setTenantId(task.getTenantId());

        return dto;
    }

    public static ProcessDefinitionDto convertToProcessDefinitionDto(ProcessDefinition processDefinition) {
        if (processDefinition == null) {
            return null;
        }

        ProcessDefinitionDto dto = new ProcessDefinitionDto();
        dto.setId(processDefinition.getId());
        dto.setName(processDefinition.getName());
        dto.setKey(processDefinition.getKey());
        dto.setDescription(processDefinition.getDescription());
        dto.setVersion(processDefinition.getVersion());
        dto.setCategory(processDefinition.getCategory());
        dto.setResourceName(processDefinition.getResourceName());
        dto.setDeploymentId(processDefinition.getDeploymentId());
        dto.setDiagramResourceName(processDefinition.getDiagramResourceName());
        dto.setTenantId(processDefinition.getTenantId());
        dto.setSuspended(processDefinition.isSuspended());

        return dto;
    }

    public static ProcessInstanceDto convertToProcessInstanceDto(ProcessInstance processInstance) {
        if (processInstance == null) {
            return null;
        }

        ProcessInstanceDto dto = new ProcessInstanceDto();
        dto.setId(processInstance.getId());
        dto.setName(processInstance.getName());
        dto.setBusinessKey(processInstance.getBusinessKey());
        dto.setProcessDefinitionId(processInstance.getProcessDefinitionId());
        dto.setProcessDefinitionKey(processInstance.getProcessDefinitionKey());
        dto.setActivityId(processInstance.getActivityId());
        dto.setEnded(processInstance.isEnded());
        dto.setSuspended(processInstance.isSuspended());
        dto.setTenantId(processInstance.getTenantId());

        return dto;
    }

    public static HistoryActivityDto convertToHistoryActivityDto(HistoricActivityInstance historicActivity) {
        if (historicActivity == null) {
            return null;
        }

        HistoryActivityDto dto = new HistoryActivityDto();
        dto.setId(historicActivity.getId());
        dto.setActivityId(historicActivity.getActivityId());
        dto.setActivityName(historicActivity.getActivityName());
        dto.setActivityType(historicActivity.getActivityType());
        dto.setProcessDefinitionId(historicActivity.getProcessDefinitionId());
        dto.setProcessInstanceId(historicActivity.getProcessInstanceId());
        dto.setExecutionId(historicActivity.getExecutionId());
        dto.setTaskId(historicActivity.getTaskId());
        dto.setCalledProcessInstanceId(historicActivity.getCalledProcessInstanceId());
        dto.setAssignee(historicActivity.getAssignee());
        
        if (historicActivity.getStartTime() != null) {
            dto.setStartTime(convertToLocalDateTime(historicActivity.getStartTime()));
        }
        
        if (historicActivity.getEndTime() != null) {
            dto.setEndTime(convertToLocalDateTime(historicActivity.getEndTime()));
        }
        
        dto.setDurationInMillis(historicActivity.getDurationInMillis());
        dto.setTenantId(historicActivity.getTenantId());

        return dto;
    }

    public static JobDto convertToJobDto(Job job) {
        if (job == null) {
            return null;
        }

        JobDto dto = new JobDto();
        dto.setId(job.getId());
        dto.setProcessInstanceId(job.getProcessInstanceId());
        dto.setExecutionId(job.getExecutionId());
        dto.setProcessDefinitionId(job.getProcessDefinitionId());
        dto.setRetries(String.valueOf(job.getRetries()));
        dto.setExceptionMessage(job.getExceptionMessage());
        dto.setJobHandlerType(job.getJobHandlerType());
        dto.setJobHandlerConfiguration(job.getJobHandlerConfiguration());
        
        if (job.getCreateTime() != null) {
            dto.setCreateTime(convertToLocalDateTime(job.getCreateTime()));
        }
        
        if (job.getDuedate() != null) {
            dto.setDueDate(convertToLocalDateTime(job.getDuedate()));
        }
        
        dto.setCategory(job.getCategory());
        dto.setTenantId(job.getTenantId());
        dto.setExclusive(job.isExclusive());
        // Note: Priority might not be available in all versions of Flowable, commented out to avoid issues
        // dto.setPriority(job.getPriority());
        
        // We'll not include the JobEntity specific fields to avoid import issues
        // Additional fields will be set in the controller/service layer if needed

        return dto;
    }

    public static List<TaskDto> convertToTaskDtoList(List<Task> tasks) {
        return tasks.stream()
                .map(FlowableEntityConverter::convertToTaskDto)
                .collect(Collectors.toList());
    }

    public static List<ProcessDefinitionDto> convertToProcessDefinitionDtoList(List<ProcessDefinition> processDefinitions) {
        return processDefinitions.stream()
                .map(FlowableEntityConverter::convertToProcessDefinitionDto)
                .collect(Collectors.toList());
    }

    public static List<ProcessInstanceDto> convertToProcessInstanceDtoList(List<ProcessInstance> processInstances) {
        return processInstances.stream()
                .map(FlowableEntityConverter::convertToProcessInstanceDto)
                .collect(Collectors.toList());
    }

    public static List<HistoryActivityDto> convertToHistoryActivityDtoList(List<HistoricActivityInstance> historyActivities) {
        return historyActivities.stream()
                .map(FlowableEntityConverter::convertToHistoryActivityDto)
                .collect(Collectors.toList());
    }

    public static List<JobDto> convertToJobDtoList(List<Job> jobs) {
        return jobs.stream()
                .map(FlowableEntityConverter::convertToJobDto)
                .collect(Collectors.toList());
    }

    private static LocalDateTime convertToLocalDateTime(java.util.Date date) {
        if (date == null) {
            return null;
        }
        return Instant.ofEpochMilli(date.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }
}