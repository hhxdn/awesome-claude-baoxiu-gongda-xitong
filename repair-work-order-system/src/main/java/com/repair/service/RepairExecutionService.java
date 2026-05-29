package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.repair.dto.WorkOrderDTO;
import com.repair.entity.*;
import com.repair.exception.BusinessException;
import com.repair.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RepairExecutionService {

    @Autowired
    private WorkOrderMapper workOrderMapper;
    @Autowired
    private WorkOrderStatusHistoryMapper statusHistoryMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private NotificationService notificationService;

    @Transactional
    public void acceptWorkOrder(Long workOrderId, Long repairerId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) throw new BusinessException("Work order not found");
        if (!"dispatched".equals(workOrder.getStatus())) {
            throw new BusinessException("Work order is not in dispatched status");
        }
        if (!repairerId.equals(workOrder.getAssignedUserId())) {
            throw new BusinessException("Work order not assigned to this user");
        }

        String oldStatus = workOrder.getStatus();
        workOrder.setStatus("accepted");
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        recordHistory(workOrderId, oldStatus, "accepted", repairerId);

        notificationService.sendNotification(workOrder.getReporterId(),
                "工单已接单", "您的报修工单 " + workOrder.getWorkOrderNo() + " 已被维修人员接单",
                "status_change", workOrderId, "in_app");
    }

    @Transactional
    public void rejectWorkOrder(Long workOrderId, Long repairerId, String reason) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) throw new BusinessException("Work order not found");
        if (!"dispatched".equals(workOrder.getStatus())) {
            throw new BusinessException("Work order is not in dispatched status");
        }

        String oldStatus = workOrder.getStatus();
        workOrder.setStatus("pending_dispatch");
        workOrder.setAssignedUserId(null);
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        recordHistory(workOrderId, oldStatus, "pending_dispatch", repairerId);
    }

    @Transactional
    public void startRepair(Long workOrderId, Long repairerId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) throw new BusinessException("Work order not found");
        if (!"accepted".equals(workOrder.getStatus())) {
            throw new BusinessException("Work order must be accepted before starting repair");
        }

        String oldStatus = workOrder.getStatus();
        workOrder.setStatus("in_progress");
        workOrder.setStartTime(LocalDateTime.now());
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        recordHistory(workOrderId, oldStatus, "in_progress", repairerId);

        notificationService.sendNotification(workOrder.getReporterId(),
                "维修已开始", "您的工单 " + workOrder.getWorkOrderNo() + " 维修已开始",
                "status_change", workOrderId, "in_app");
    }

    @Transactional
    public void updateProgress(Long workOrderId, Long repairerId, String note, String photoUrl) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) throw new BusinessException("Work order not found");

        // Store progress as a comment/note in status history
        recordHistory(workOrderId, workOrder.getStatus(), workOrder.getStatus(),
                repairerId, note, photoUrl);

        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);
    }

    @Transactional
    public void completeRepair(Long workOrderId, Long repairerId, String note) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) throw new BusinessException("Work order not found");
        if (!"in_progress".equals(workOrder.getStatus())) {
            throw new BusinessException("Work order is not in progress");
        }

        String oldStatus = workOrder.getStatus();
        workOrder.setStatus("pending_acceptance");
        workOrder.setCompletionTime(LocalDateTime.now());
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        recordHistory(workOrderId, oldStatus, "pending_acceptance", repairerId, note, null);

        notificationService.sendNotification(workOrder.getReporterId(),
                "维修完成待验收", "您的工单 " + workOrder.getWorkOrderNo() + " 维修已完成，请验收",
                "status_change", workOrderId, "in_app");
    }

    @Transactional
    public void requestSupport(Long workOrderId, Long repairerId, String reason) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) throw new BusinessException("Work order not found");

        // Find team leader or admins to notify
        recordHistory(workOrderId, workOrder.getStatus(), workOrder.getStatus(),
                repairerId, "请求支援: " + reason, null);

        List<User> admins = userMapper.selectList(new QueryWrapper<User>().eq("role_id", 1));
        for (User admin : admins) {
            notificationService.sendNotification(admin.getId(),
                    "维修人员请求支援", "工单 " + workOrder.getWorkOrderNo() + " 请求支援: " + reason,
                    "support_request", workOrderId, "in_app");
        }
    }

    public IPage<WorkOrderDTO> getMyWorkOrders(Long repairerId, String status, Integer pageNum, Integer pageSize) {
        Page<WorkOrder> page = new Page<>(pageNum, pageSize);
        QueryWrapper<WorkOrder> wrapper = new QueryWrapper<WorkOrder>()
                .eq("assigned_user_id", repairerId).eq("deleted", 0);
        if (status != null && !status.isEmpty()) wrapper.eq("status", status);

        IPage<WorkOrder> workOrderPage = workOrderMapper.selectPage(page, wrapper.orderByDesc("created_at"));
        return workOrderPage.convert(wo -> WorkOrderDTO.builder()
                .id(wo.getId()).workOrderNo(wo.getWorkOrderNo())
                .reporterId(wo.getReporterId()).areaId(wo.getAreaId())
                .faultCategoryId(wo.getFaultCategoryId()).description(wo.getDescription())
                .status(wo.getStatus()).priority(wo.getPriority())
                .startTime(wo.getStartTime()).completionTime(wo.getCompletionTime())
                .createdAt(wo.getCreatedAt()).build());
    }

    @Transactional
    public void toggleAvailability(Long repairerId, Boolean available) {
        User user = userMapper.selectById(repairerId);
        if (user == null) throw new BusinessException("User not found");
        user.setStatus(available ? 1 : 0);
        userMapper.updateById(user);
    }

    public Map<String, Object> getRepairerStatistics(Long repairerId) {
        Map<String, Object> stats = new HashMap<>();
        long totalAssigned = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .eq("assigned_user_id", repairerId).eq("deleted", 0));
        long completed = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .eq("assigned_user_id", repairerId).eq("status", "completed").eq("deleted", 0));
        long inProgress = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .eq("assigned_user_id", repairerId).in("status", Arrays.asList("accepted", "in_progress"))
                .eq("deleted", 0));

        stats.put("totalAssigned", totalAssigned);
        stats.put("completed", completed);
        stats.put("inProgress", inProgress);
        stats.put("completionRate", totalAssigned > 0 ?
                Math.round((double) completed / totalAssigned * 10000.0) / 100.0 : 0.0);

        // Average repair time
        List<WorkOrder> completedOrders = workOrderMapper.selectList(new QueryWrapper<WorkOrder>()
                .eq("assigned_user_id", repairerId).eq("status", "completed")
                .isNotNull("start_time").isNotNull("completion_time").eq("deleted", 0));
        double avgTime = completedOrders.stream()
                .filter(wo -> wo.getStartTime() != null && wo.getCompletionTime() != null)
                .mapToLong(wo -> ChronoUnit.MINUTES.between(wo.getStartTime(), wo.getCompletionTime()))
                .average().orElse(0.0);
        stats.put("averageRepairTime", Math.round(avgTime * 100.0) / 100.0);

        return stats;
    }

    private void recordHistory(Long workOrderId, String oldStatus, String newStatus,
                                Long operatorId) {
        recordHistory(workOrderId, oldStatus, newStatus, operatorId, null, null);
    }

    private void recordHistory(Long workOrderId, String oldStatus, String newStatus,
                                Long operatorId, String note, String photoUrl) {
        WorkOrderStatusHistory history = WorkOrderStatusHistory.builder()
                .workOrderId(workOrderId).oldStatus(oldStatus).newStatus(newStatus)
                .operatorId(operatorId).createdAt(LocalDateTime.now()).build();
        statusHistoryMapper.insert(history);
    }
}
