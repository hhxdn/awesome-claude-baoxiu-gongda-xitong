package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.entity.*;
import com.repair.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class StatisticsService {

    @Autowired
    private WorkOrderMapper workOrderMapper;
    @Autowired
    private EvaluationMapper evaluationMapper;
    @Autowired
    private FaultCategoryMapper faultCategoryMapper;
    @Autowired
    private AreaMapper areaMapper;
    @Autowired
    private UserMapper userMapper;

    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> stats = new LinkedHashMap<>();

        long totalWorkOrders = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>().eq("deleted", 0));
        long pendingCount = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>().eq("status", "pending_dispatch").eq("deleted", 0));
        long dispatchedCount = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>().eq("status", "dispatched").eq("deleted", 0));
        long inProgressCount = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>().in("status", Arrays.asList("accepted", "in_progress")).eq("deleted", 0));
        long pendingAcceptanceCount = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>().eq("status", "pending_acceptance").eq("deleted", 0));
        long completedCount = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>().eq("status", "completed").eq("deleted", 0));
        long todayCount = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .ge("created_at", LocalDate.now().atStartOfDay()).eq("deleted", 0));

        // Average resolution time
        List<WorkOrder> completed = workOrderMapper.selectList(new QueryWrapper<WorkOrder>()
                .eq("status", "completed").isNotNull("start_time").isNotNull("completion_time").eq("deleted", 0));
        double avgTime = completed.stream()
                .filter(wo -> wo.getStartTime() != null && wo.getCompletionTime() != null)
                .mapToLong(wo -> ChronoUnit.MINUTES.between(wo.getStartTime(), wo.getCompletionTime()))
                .average().orElse(0.0);

        // Average satisfaction
        List<Evaluation> evaluations = evaluationMapper.selectList(null);
        double avgRating = evaluations.stream().mapToInt(Evaluation::getRating).average().orElse(0.0);

        stats.put("totalWorkOrders", totalWorkOrders);
        stats.put("pendingCount", pendingCount);
        stats.put("dispatchedCount", dispatchedCount);
        stats.put("inProgressCount", inProgressCount);
        stats.put("pendingAcceptanceCount", pendingAcceptanceCount);
        stats.put("completedCount", completedCount);
        stats.put("todayCount", todayCount);
        stats.put("averageResolutionTime", Math.round(avgTime * 100.0) / 100.0);
        stats.put("averageSatisfaction", Math.round(avgRating * 100.0) / 100.0);

        // Completion rate
        stats.put("completionRate", totalWorkOrders > 0 ?
                Math.round((double) completedCount / totalWorkOrders * 10000.0) / 100.0 : 0.0);

        return stats;
    }

    public Map<String, Object> getCategoryAnalysis(String startDate, String endDate) {
        QueryWrapper<WorkOrder> wrapper = buildDateWrapper(startDate, endDate);

        List<WorkOrder> orders = workOrderMapper.selectList(wrapper);
        List<FaultCategory> categories = faultCategoryMapper.selectList(
                new QueryWrapper<FaultCategory>().eq("deleted", 0));

        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> distribution = new ArrayList<>();
        for (FaultCategory cat : categories) {
            if (cat.getParentId() == 0) {
                long count = orders.stream().filter(o -> o.getFaultCategoryId().equals(cat.getId())).count();
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("categoryId", cat.getId());
                item.put("categoryName", cat.getName());
                item.put("count", count);
                distribution.add(item);
            }
        }
        result.put("distribution", distribution);

        // Trend data (last 30 days)
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = 29; i >= 0; i--) {
            LocalDate date = now.minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
            long count = orders.stream()
                    .filter(o -> o.getCreatedAt() != null &&
                            o.getCreatedAt().toLocalDate().equals(date))
                    .count();
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("date", dateStr);
            point.put("count", count);
            trend.add(point);
        }
        result.put("trend", trend);

        return result;
    }

    public Map<String, Object> getAreaAnalysis(String startDate, String endDate) {
        QueryWrapper<WorkOrder> wrapper = buildDateWrapper(startDate, endDate);

        List<WorkOrder> orders = workOrderMapper.selectList(wrapper);
        List<Area> areas = areaMapper.selectList(new QueryWrapper<Area>().eq("deleted", 0));

        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> ranking = new ArrayList<>();
        for (Area area : areas) {
            long count = orders.stream().filter(o -> o.getAreaId().equals(area.getId())).count();
            if (count > 0) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("areaId", area.getId());
                item.put("areaName", area.getName());
                item.put("count", count);
                ranking.add(item);
            }
        }
        ranking.sort((a, b) -> Long.compare((Long) b.get("count"), (Long) a.get("count")));
        result.put("ranking", ranking);

        return result;
    }

    public Map<String, Object> getPersonnelWorkload(String startDate, String endDate) {
        QueryWrapper<WorkOrder> wrapper = buildDateWrapper(startDate, endDate);
        List<WorkOrder> orders = workOrderMapper.selectList(wrapper);
        List<User> users = userMapper.selectList(new QueryWrapper<User>().eq("status", 1));

        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> workload = new ArrayList<>();
        for (User user : users) {
            long total = orders.stream().filter(o -> user.getId().equals(o.getAssignedUserId())).count();
            long completed = orders.stream().filter(o -> user.getId().equals(o.getAssignedUserId())
                    && "completed".equals(o.getStatus())).count();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("userId", user.getId());
            item.put("userName", user.getRealName());
            item.put("totalAssigned", total);
            item.put("completed", completed);
            item.put("completionRate", total > 0 ?
                    Math.round((double) completed / total * 10000.0) / 100.0 : 0.0);
            workload.add(item);
        }
        workload.sort((a, b) -> Long.compare((Long) b.get("totalAssigned"), (Long) a.get("totalAssigned")));
        result.put("workload", workload);

        return result;
    }

    public Map<String, Object> getTimeAnalysis(String startDate, String endDate) {
        QueryWrapper<WorkOrder> wrapper = buildDateWrapper(startDate, endDate);
        List<WorkOrder> orders = workOrderMapper.selectList(wrapper);

        Map<String, Object> result = new LinkedHashMap<>();

        // Daily trend
        List<Map<String, Object>> dailyTrend = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = 29; i >= 0; i--) {
            LocalDate date = now.minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
            long created = orders.stream().filter(o -> o.getCreatedAt() != null
                    && o.getCreatedAt().toLocalDate().equals(date)).count();
            long completed = orders.stream().filter(o -> o.getCompletionTime() != null
                    && o.getCompletionTime().toLocalDate().equals(date)).count();
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("date", dateStr);
            point.put("created", created);
            point.put("completed", completed);
            dailyTrend.add(point);
        }
        result.put("dailyTrend", dailyTrend);

        // Hourly distribution
        Map<Integer, Long> hourlyDist = new LinkedHashMap<>();
        for (int h = 0; h < 24; h++) {
            final int hour = h;
            long count = orders.stream().filter(o -> o.getCreatedAt() != null
                    && o.getCreatedAt().getHour() == hour).count();
            hourlyDist.put(h, count);
        }
        result.put("hourlyDistribution", hourlyDist);

        return result;
    }

    public Map<String, Object> getResponseTimeAnalysis(String startDate, String endDate) {
        QueryWrapper<WorkOrder> wrapper = buildDateWrapper(startDate, endDate);
        wrapper.eq("status", "completed").isNotNull("start_time").isNotNull("completion_time");
        List<WorkOrder> orders = workOrderMapper.selectList(wrapper);

        Map<String, Object> result = new LinkedHashMap<>();

        List<Long> times = orders.stream()
                .filter(o -> o.getStartTime() != null && o.getCompletionTime() != null)
                .map(o -> ChronoUnit.MINUTES.between(o.getStartTime(), o.getCompletionTime()))
                .sorted()
                .collect(Collectors.toList());

        if (!times.isEmpty()) {
            result.put("minTime", times.get(0));
            result.put("maxTime", times.get(times.size() - 1));
            result.put("medianTime", times.get(times.size() / 2));
            result.put("averageTime", Math.round(times.stream().mapToLong(Long::longValue).average().orElse(0) * 100.0) / 100.0);

            // Distribution buckets
            Map<String, Long> buckets = new LinkedHashMap<>();
            buckets.put("< 30分钟", times.stream().filter(t -> t < 30).count());
            buckets.put("30分钟-1小时", times.stream().filter(t -> t >= 30 && t < 60).count());
            buckets.put("1-4小时", times.stream().filter(t -> t >= 60 && t < 240).count());
            buckets.put("4-8小时", times.stream().filter(t -> t >= 240 && t < 480).count());
            buckets.put("8-24小时", times.stream().filter(t -> t >= 480 && t < 1440).count());
            buckets.put("> 24小时", times.stream().filter(t -> t >= 1440).count());
            result.put("timeDistribution", buckets);
        }

        return result;
    }

    public Map<String, Object> getSatisfactionAnalysis(String startDate, String endDate) {
        List<Evaluation> evaluations = evaluationMapper.selectList(null);

        Map<String, Object> result = new LinkedHashMap<>();
        double avgRating = evaluations.stream().mapToInt(Evaluation::getRating).average().orElse(0.0);
        result.put("averageRating", Math.round(avgRating * 100.0) / 100.0);
        result.put("totalEvaluations", evaluations.size());

        Map<Integer, Long> distribution = new LinkedHashMap<>();
        for (int i = 1; i <= 5; i++) {
            final int r = i;
            distribution.put(i, evaluations.stream().filter(e -> e.getRating() == r).count());
        }
        result.put("ratingDistribution", distribution);

        return result;
    }

    public String exportExcelReport(String reportType, String startDate, String endDate) {
        StringBuilder sb = new StringBuilder();
        sb.append("报表类型: ").append(reportType).append("\n");
        sb.append("时间范围: ").append(startDate).append(" ~ ").append(endDate).append("\n\n");
        // Simple CSV export
        Map<String, Object> dashboard = getDashboardStatistics();
        sb.append("指标,数值\n");
        dashboard.forEach((k, v) -> sb.append(k).append(",").append(v).append("\n"));
        return sb.toString();
    }

    public Map<String, Object> getPeriodComparison(String p1Start, String p1End, String p2Start, String p2End) {
        Map<String, Object> result = new LinkedHashMap<>();

        QueryWrapper<WorkOrder> w1 = buildDateWrapper(p1Start, p1End);
        QueryWrapper<WorkOrder> w2 = buildDateWrapper(p2Start, p2End);

        long total1 = workOrderMapper.selectCount(w1);
        long total2 = workOrderMapper.selectCount(w2);
        long completed1 = workOrderMapper.selectCount(w1.clone().eq("status", "completed"));
        long completed2 = workOrderMapper.selectCount(w2.clone().eq("status", "completed"));

        result.put("period1Total", total1);
        result.put("period2Total", total2);
        result.put("period1Completed", completed1);
        result.put("period2Completed", completed2);
        result.put("totalChange", total1 > 0 ?
                Math.round((double) (total2 - total1) / total1 * 10000.0) / 100.0 : 0.0);
        result.put("completedChange", completed1 > 0 ?
                Math.round((double) (completed2 - completed1) / completed1 * 10000.0) / 100.0 : 0.0);

        return result;
    }

    private QueryWrapper<WorkOrder> buildDateWrapper(String startDate, String endDate) {
        QueryWrapper<WorkOrder> wrapper = new QueryWrapper<WorkOrder>().eq("deleted", 0);
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge("created_at", LocalDate.parse(startDate).atStartOfDay());
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le("created_at", LocalDate.parse(endDate).plusDays(1).atStartOfDay());
        }
        return wrapper;
    }
}
