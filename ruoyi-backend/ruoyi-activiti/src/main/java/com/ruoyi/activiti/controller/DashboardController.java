package com.ruoyi.activiti.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/activiti/dashboard")
public class DashboardController extends BaseController {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private TaskService taskService;

    @GetMapping("/stats")
    public AjaxResult getStats() {
        Map<String, Object> stats = new HashMap<>();

        // 运行中
        long running = runtimeService.createProcessInstanceQuery().count();
        stats.put("running", running);

        // 已完成
        long completed = historyService.createHistoricProcessInstanceQuery().finished().count();
        stats.put("completed", completed);

        // 待办任务
        long pendingTasks = taskService.createTaskQuery().count();
        stats.put("pendingTasks", pendingTasks);

        // 平均审批时长（小时）
        List<HistoricTaskInstance> finishedTasks = historyService.createHistoricTaskInstanceQuery()
                .finished().list();
        if (!finishedTasks.isEmpty()) {
            long totalMillis = 0;
            int count = 0;
            for (HistoricTaskInstance t : finishedTasks) {
                if (t.getStartTime() != null && t.getEndTime() != null) {
                    totalMillis += t.getEndTime().getTime() - t.getStartTime().getTime();
                    count++;
                }
            }
            stats.put("avgApprovalHours", count > 0 ? Math.round(totalMillis * 10.0 / count / 3600000) / 10.0 : 0);
        } else {
            stats.put("avgApprovalHours", 0);
        }

        return AjaxResult.success(stats);
    }

    @GetMapping("/taskRanking")
    public AjaxResult getTaskRanking() {
        List<Task> allTasks = taskService.createTaskQuery().list();
        Map<String, Long> countByAssignee = allTasks.stream()
                .filter(t -> t.getAssignee() != null)
                .collect(Collectors.groupingBy(Task::getAssignee, Collectors.counting()));

        List<Map<String, Object>> ranking = countByAssignee.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .map(e -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("assignee", e.getKey());
                    item.put("count", e.getValue());
                    return item;
                })
                .collect(Collectors.toList());

        return AjaxResult.success(ranking);
    }

    @GetMapping("/trend")
    public AjaxResult getTrend() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            Calendar day = (Calendar) cal.clone();
            day.add(Calendar.DAY_OF_MONTH, -i);
            Date dayStart = day.getTime();
            day.add(Calendar.DAY_OF_MONTH, 1);
            Date dayEnd = day.getTime();

            long started = historyService.createHistoricProcessInstanceQuery()
                    .startedAfter(dayStart).startedBefore(dayEnd).count();
            long finished = historyService.createHistoricProcessInstanceQuery()
                    .finishedAfter(dayStart).finishedBefore(dayEnd).count();

            Map<String, Object> item = new HashMap<>();
            item.put("date", String.format("%tF", dayStart));
            item.put("started", started);
            item.put("finished", finished);
            trend.add(item);
        }

        return AjaxResult.success(trend);
    }
}
