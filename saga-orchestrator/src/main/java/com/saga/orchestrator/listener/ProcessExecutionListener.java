package com.saga.orchestrator.listener;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.ExecutionListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component("processExecutionListener")
public class ProcessExecutionListener implements ExecutionListener {

    @Override
    public void notify(DelegateExecution execution) {
        String eventName = execution.getEventName();
        String activityId = execution.getCurrentActivityId();
        String activityName = execution.getCurrentActivityName();
        
        log.info("[FLOW] ====================================");
        log.info("[FLOW] Event: {}", eventName);
        log.info("[FLOW] Activity ID: {}", activityId);
        log.info("[FLOW] Activity Name: {}", activityName);
        log.info("[FLOW] Execution ID: {}", execution.getId());
        log.info("[FLOW] Process Instance ID: {}", execution.getProcessInstanceId());
        log.info("[FLOW] Business Key: {}", execution.getProcessInstanceBusinessKey());
        log.info("[FLOW] ====================================");
    }
}
