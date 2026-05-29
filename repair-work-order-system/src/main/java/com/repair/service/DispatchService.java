package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.repair.entity.*;
import com.repair.exception.BusinessException;
import com.repair.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class DispatchService {

    @Autowired
    private WorkOrderMapper workOrderMapper;
    @Autowired
    private DispatchRecordMapper dispatchRecordMapper;
    @Autowired
    private TeamMemberMapper teamMemberMapper;
    @Autowired
    private MaintenanceTeamMapper maintenanceTeamMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private NotificationService notificationService;

    @Transactional
    public void manualDispatch(Long workOrderId, Long assignedUserId, Long assignedTeamId,
                                Long dispatcherId, String remark) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) throw new BusinessException("Work order not found");
        if (!"pending_dispatch".equals(workOrder.getStatus())) {
            throw new BusinessException("Work order is not in pending_dispatch status");
        }

        workOrder.setAssignedUserId(assignedUserId);
        workOrder.setAssignedTeamId(assignedTeamId);
        workOrder.setStatus("dispatched");
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        DispatchRecord record = DispatchRecord.builder()
                .workOrderId(workOrderId).assignedUserId(assignedUserId)
                .assignedTeamId(assignedTeamId).dispatchType("manual")
                .dispatchNotes(remark).dispatcherId(dispatcherId)
                .dispatchTime(LocalDateTime.now()).createdAt(LocalDateTime.now()).build();
        dispatchRecordMapper.insert(record);

        if (assignedUserId != null) {
            notificationService.sendNotification(assignedUserId,
                    "新工单分配", "您有新工单 " + workOrder.getWorkOrderNo() + " 待处理",
                    "dispatch", workOrderId, "in_app");
        }
    }

    @Transactional
    public void intelligentDispatch(Long workOrderId, Long dispatcherId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) throw new BusinessException("Work order not found");

        Long assignedUserId = findBestAvailableUser(workOrder.getAreaId(), workOrder.getFaultCategoryId());
        if (assignedUserId == null) {
            throw new BusinessException("No available personnel for dispatch");
        }

        User user = userMapper.selectById(assignedUserId);
        Long teamId = null;
        if (user != null) {
            TeamMember member = teamMemberMapper.selectOne(
                    new QueryWrapper<TeamMember>().eq("user_id", assignedUserId));
            if (member != null) teamId = member.getTeamId();
        }

        workOrder.setAssignedUserId(assignedUserId);
        workOrder.setAssignedTeamId(teamId);
        workOrder.setStatus("dispatched");
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        DispatchRecord record = DispatchRecord.builder()
                .workOrderId(workOrderId).assignedUserId(assignedUserId)
                .assignedTeamId(teamId).dispatchType("intelligent")
                .dispatcherId(dispatcherId).dispatchTime(LocalDateTime.now())
                .createdAt(LocalDateTime.now()).build();
        dispatchRecordMapper.insert(record);

        notificationService.sendNotification(assignedUserId,
                "智能派单", "系统已自动为您分配工单 " + workOrder.getWorkOrderNo(),
                "dispatch", workOrderId, "in_app");
    }

    @Transactional
    public void reassign(Long workOrderId, Long newAssignedUserId, Long newAssignedTeamId,
                          Long operatorId, String remark) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) throw new BusinessException("Work order not found");

        Long oldUserId = workOrder.getAssignedUserId();
        workOrder.setAssignedUserId(newAssignedUserId);
        workOrder.setAssignedTeamId(newAssignedTeamId);
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        DispatchRecord record = DispatchRecord.builder()
                .workOrderId(workOrderId).assignedUserId(newAssignedUserId)
                .assignedTeamId(newAssignedTeamId).dispatchType("reassignment")
                .dispatchNotes(remark).dispatcherId(operatorId)
                .dispatchTime(LocalDateTime.now()).createdAt(LocalDateTime.now()).build();
        dispatchRecordMapper.insert(record);

        if (newAssignedUserId != null) {
            notificationService.sendNotification(newAssignedUserId,
                    "工单改派", "工单 " + workOrder.getWorkOrderNo() + " 已重新分配给您",
                    "reassign", workOrderId, "in_app");
        }
    }

    @Transactional
    public void batchDispatch(List<Long> workOrderIds, Long assignedUserId,
                               Long assignedTeamId, Long dispatcherId) {
        for (Long id : workOrderIds) {
            try {
                manualDispatch(id, assignedUserId, assignedTeamId, dispatcherId, "批量派单");
            } catch (Exception e) {
                log.warn("Failed to dispatch work order {}: {}", id, e.getMessage());
            }
        }
    }

    public IPage<DispatchRecord> getDispatchHistory(Long workOrderId, Integer pageNum, Integer pageSize) {
        Page<DispatchRecord> page = new Page<>(pageNum, pageSize);
        QueryWrapper<DispatchRecord> wrapper = new QueryWrapper<>();
        if (workOrderId != null) wrapper.eq("work_order_id", workOrderId);
        return dispatchRecordMapper.selectPage(page, wrapper.orderByDesc("dispatch_time"));
    }

    private Long findBestAvailableUser(Long areaId, Long categoryId) {
        // Find users in the same area who are currently available (fewest active work orders)
        List<TeamMember> members = teamMemberMapper.selectList(null);
        Long bestUserId = null;
        long minWorkload = Long.MAX_VALUE;

        for (TeamMember member : members) {
            User user = userMapper.selectById(member.getUserId());
            if (user == null || user.getStatus() != 1) continue;

            long activeCount = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                    .eq("assigned_user_id", user.getId())
                    .in("status", "dispatched", "accepted", "in_progress")
                    .eq("deleted", 0));

            if (activeCount < minWorkload) {
                minWorkload = activeCount;
                bestUserId = user.getId();
            }
        }

        return bestUserId;
    }
}
