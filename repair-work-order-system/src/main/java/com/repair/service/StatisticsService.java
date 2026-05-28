package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.dto.DashboardStatisticsDTO;
import com.repair.entity.WorkOrder;
import com.repair.mapper.WorkOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class StatisticsService {

    @Autowired
    private WorkOrderMapper workOrderMapper;

    public DashboardStatisticsDTO getDashboardStatistics() {
        long totalWorkOrders = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .eq("deleted", 0));

        long pendingCount = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .eq("status", "pending_dispatch")
                .eq("deleted", 0));

        long inProgressCount = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .in("status", "dispatched", "in_progress")
           .eq("deleted", 0));

        long completedCount = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .eq("status", "completed")
              .eq("deleted", 0));

        return DashboardStatisticsDTO.builder()
           .totalWorkOrders(totalWorkOrders)
                .pendingCount(pendingCount)
         .inProgressCount(inProgressCount)
             .completedCount(completedCount)
       .averageResolutionTime(0.0)
                .averageSatisfactionRating(0.0)
             .build();
    }

    public Long getWorkOrderCountByStatus(String status) {
     return workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
           .eq("status", status)
                .eq("deleted", 0));
    }

    public Long getWorkOrderCountByArea(Long areaId) {
        return workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .eq("area_id", areaId)
                .eq("deleted", 0));
    }

    public Long getWorkOrderCountByCategory(Long categoryId) {
        return workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
            .eq("fault_category_id", categoryId)
              .eq("deleted", 0));
    }

    public Long getPersonnelWorkOrderCount(Long userId) {
        return workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .eq("assigned_user_id", userId)
             .eq("deleted", 0));
    }

    public Long getPersonnelCompletedCount(Long userId) {
        return workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .eq("assigned_user_id", userId)
                .eq("status", "completed")
           .eq("deleted", 0));
    }
}
