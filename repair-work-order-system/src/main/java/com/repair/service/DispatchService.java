package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.entity.DispatchRecord;
import com.repair.entity.WorkOrder;
import com.repair.exception.BusinessException;
import com.repair.mapper.DispatchRecordMapper;
import com.repair.mapper.WorkOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class DispatchService {

    @Autowired
    private WorkOrderMapper workOrderMapper;

    @Autowired
    private DispatchRecordMapper dispatchRecordMapper;

    public void manualDispatch(Long workOrderId, Long assignedUserId, Long assignedTeamId, String notes, Long dispatcherId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
            throw new BusinessException("Work order not found");
     }

        workOrder.setAssignedUserId(assignedUserId);
        workOrder.setAssignedTeamId(assignedTeamId);
        workOrder.setStatus("dispatched");
      workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        DispatchRecord record = DispatchRecord.builder()
            .workOrderId(workOrderId)
             .assignedUserId(assignedUserId)
           .assignedTeamId(assignedTeamId)
         .dispatchType("manual")
            .dispatchNotes(notes)
          .dispatcherId(dispatcherId)
           .dispatchTime(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();
        dispatchRecordMapper.insert(record);
    }

    public void intelligentDispatch(Long workOrderId, Long dispatcherId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
            throw new BusinessException("Work order not found");
        }
        Long assignedUserId = findBestAvailableUser(workOrder.getAreaId());
        if (assignedUserId == null) {
          throw new BusinessException("No available personnel for dispatch");
        }

        workOrder.setAssignedUserId(assignedUserId);
        workOrder.setStatus("dispatched");
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        DispatchRecord record = DispatchRecord.builder()
            .workOrderId(workOrderId)
                .assignedUserId(assignedUserId)
                .dispatchType("intelligent")
             .dispatcherId(dispatcherId)
          .dispatchTime(LocalDateTime.now())
            .createdAt(LocalDateTime.now())
                .build();
        dispatchRecordMapper.insert(record);
    }

    public void reassignWorkOrder(Long workOrderId, Long newAssignedUserId, String reason, Long operatorId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
            throw new BusinessException("Work order not found");
        }

        workOrder.setAssignedUserId(newAssignedUserId);
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        DispatchRecord record = DispatchRecord.builder()
             .workOrderId(workOrderId)
                .assignedUserId(newAssignedUserId)
                .dispatchType("reassignment")
                .dispatchNotes(reason)
                .dispatcherId(operatorId)
              .dispatchTime(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
           .build();
        dispatchRecordMapper.insert(record);
    }

    public void suspendWorkOrder(Long workOrderId, String reason) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
            throw new BusinessException("Work order not found");
        }

        workOrder.setStatus("suspended");
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);
    }

    public void resumeWorkOrder(Long workOrderId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
         throw new BusinessException("Work order not found");
        }

        workOrder.setStatus("in_progress");
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);
    }

    public void closeWorkOrder(Long workOrderId, String reason) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
         throw new BusinessException("Work order not found");
        }

        workOrder.setStatus("closed");
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);
    }

    public List<DispatchRecord> getDispatchHistory(Long workOrderId) {
     return dispatchRecordMapper.selectList(new QueryWrapper<DispatchRecord>()
                .eq("work_order_id", workOrderId)
                .orderByAsc("dispatch_time"));
    }

    private Long findBestAvailableUser(Long areaId) {
        return null;
    }
}
