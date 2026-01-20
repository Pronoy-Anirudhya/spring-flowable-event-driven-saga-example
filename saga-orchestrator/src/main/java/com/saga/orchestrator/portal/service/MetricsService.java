package com.saga.orchestrator.portal.service;

import com.saga.orchestrator.portal.dto.BottleneckMetricDto;
import com.saga.orchestrator.portal.dto.MetricSummaryDto;
import com.saga.orchestrator.portal.util.FlowableEntityConverter;
import org.flowable.engine.HistoryService;
import org.flowable.engine.ManagementService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.job.api.Job;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MetricsService {

    @Autowired
    private HistoryService historyService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private ManagementService managementService;

    public MetricSummaryDto getSummaryMetrics() {
        // Count active process instances (not finished)
        long activeInstances = historyService.createHistoricProcessInstanceQuery()
                .unfinished()
                .count();

        // Count completed today
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        long completedToday = historyService.createHistoricProcessInstanceQuery()
                .finishedAfter(Date.from(startOfToday.atZone(ZoneId.systemDefault()).toInstant()))
                .count();

        // Count open tasks
        long openTasks = taskService.createTaskQuery()
                .active()
                .count();

        MetricSummaryDto metrics = new MetricSummaryDto();
        metrics.setActiveInstances(activeInstances);
        metrics.setCompletedToday(completedToday);
        metrics.setOpenTasks(openTasks);

        return metrics;
    }

    public List<BottleneckMetricDto> getTopBottleneckTasks(int limit) {
        // Calculate average duration for completed tasks in the last 30 days
        LocalDateTime thirtyDaysAgo = LocalDate.now().minusDays(30).atStartOfDay();
        Date fromDate = Date.from(thirtyDaysAgo.atZone(ZoneId.systemDefault()).toInstant());

        List<HistoricActivityInstance> completedActivities = historyService.createHistoricActivityInstanceQuery()
                .finished()
                .activityType("userTask") // Only user tasks
                .finishedAfter(fromDate)
                .list();

        // Group by activity name and calculate average duration
        Map<String, List<HistoricActivityInstance>> groupedByActivity = completedActivities.stream()
                .filter(activity -> activity.getActivityName() != null) // Only tasks with names
                .collect(Collectors.groupingBy(HistoricActivityInstance::getActivityName));

        List<BottleneckMetricDto> bottlenecks = groupedByActivity.entrySet().stream()
                .map(entry -> {
                    String taskName = entry.getKey();
                    List<HistoricActivityInstance> activities = entry.getValue();

                    // Calculate average duration in days
                    double avgDurationInDays = activities.stream()
                            .filter(activity -> activity.getDurationInMillis() != null)
                            .mapToLong(HistoricActivityInstance::getDurationInMillis)
                            .average()
                            .orElse(0.0) / (1000.0 * 60 * 60 * 24); // Convert milliseconds to days

                    BottleneckMetricDto dto = new BottleneckMetricDto();
                    dto.setTaskName(taskName);
                    dto.setAvgDurationInDays(avgDurationInDays);
                    dto.setExecutionCount((long) activities.size());

                    return dto;
                })
                .sorted((a, b) -> Double.compare(b.getAvgDurationInDays(), a.getAvgDurationInDays())) // Sort by duration descending
                .limit(limit)
                .collect(Collectors.toList());

        return bottlenecks;
    }
}