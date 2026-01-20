package com.saga.orchestrator.portal.service;

import com.saga.orchestrator.portal.dto.JobDto;
import com.saga.orchestrator.portal.util.FlowableEntityConverter;
import lombok.RequiredArgsConstructor;
import org.flowable.engine.ManagementService;
import org.flowable.job.api.Job;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final ManagementService managementService;

    public List<JobDto> getAllJobs() {
        // Get timer jobs
        List<Job> timerJobs = managementService.createTimerJobQuery().list();
        // Get dead letter jobs
        List<Job> deadLetterJobs = managementService.createDeadLetterJobQuery().list();
        
        // Combine all jobs
        timerJobs.addAll(deadLetterJobs);
        
        return FlowableEntityConverter.convertToJobDtoList(timerJobs);
    }

    public List<JobDto> getTimerJobs() {
        List<Job> timerJobs = managementService.createTimerJobQuery().list();
        return FlowableEntityConverter.convertToJobDtoList(timerJobs);
    }

    public List<JobDto> getDeadLetterJobs() {
        List<Job> deadLetterJobs = managementService.createDeadLetterJobQuery().list();
        return FlowableEntityConverter.convertToJobDtoList(deadLetterJobs);
    }

    public void moveJobBackToExecutableQueue(String jobId) {
        try {
            // Move dead letter job back to executable queue
            managementService.moveDeadLetterJobToExecutableJob(jobId, 0); // 0 retries means reset to original
        } catch (Exception e) {
            // If it's not a dead letter job, try to recreate it as an async job if it was one
            throw new RuntimeException("Could not move job back to executable queue: " + e.getMessage(), e);
        }
    }
}