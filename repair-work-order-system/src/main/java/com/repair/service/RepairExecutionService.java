package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.repair.entity.WorkOrder;
import com.repair.exception.BusinessException;
import com.repair.mapper.WorkOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
public class RepairExecutionService {

    @Autowired
    private WorkOrderMapper workOrderMapper;

    public void acceptWorkOrder(Long workOrderId, Long userId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
            throw new BusinessException("Work order not found");
        }

        if (!workOrder.getAssignedUserId().equals(userId)) {
         throw new BusinessException("Work order not assigned to this user");
        }

        workOrder.setStatus("accepted");
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);
    }

    public void rejectWorkOrder(Long workOrderId, String reason, Long userId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
       throw new BusinessException("Work order not found");
        }

        workOrder.setStatus("pending_dispatch");
        workOrder.setAssignedUserId(null);
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);
    }

    public void startRepair(Long workOrderId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
        throw new BusinessException("Work order not found");
        }

        workOrder.setStatus("in_progress");
        workOrder.setStartTime(LocalDateTime.now());
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);
    }

    public void completeRepair(Long workOrderId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
       throw new BusinessException("Work order not found");
        }

      workOrder.setStatus("pending_acceptance");
        workOrder.setCompletionTime(LocalDateTime.now());
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);
    }

    public IPage<WorkOrder> getPersonalWorkOrders(Long userId, String status, Integer pageNum, Integer pageSize) {
        Page<WorkOrder> page = new Page<>(pageNum, pageSize);
     QueryWrapper<WorkOrder> wrapper = new QueryWrapper<WorkOrder>()
                .eq("assigned_user_id", userId)
                .eq("deleted", 0);

        if (status != null) {
        wrapper.eq("status", status);
        }

        return workOrderMapper.selectPage(page, wrapper.orderByDesc("created_at"));
    }

    public Long getRepairDuration(Long workOrderId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null || workOrder.getStartTime() == null || workOrder.getCompletionTime() == null) {
            return 0L;
      }

      return ChronoUnit.MINUTES.between(workOrder.getStartTime(), workOrder.getCompletionTime());
    }

    public void setAvailabilityStatus(Long userId, Integer status) {
    }
}
