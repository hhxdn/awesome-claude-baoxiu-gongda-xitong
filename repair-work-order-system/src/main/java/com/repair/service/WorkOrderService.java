package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.repair.dto.WorkOrderDTO;
import com.repair.entity.WorkOrder;
import com.repair.entity.WorkOrderStatusHistory;
import com.repair.exception.BusinessException;
import com.repair.mapper.WorkOrderMapper;
import com.repair.mapper.WorkOrderStatusHistoryMapper;
import com.repair.util.WorkOrderUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class WorkOrderService {

    @Autowired
    private WorkOrderMapper workOrderMapper;

    @Autowired
    private WorkOrderStatusHistoryMapper statusHistoryMapper;

    public WorkOrderDTO createWorkOrder(WorkOrderDTO dto) {
        WorkOrder workOrder = WorkOrder.builder()
           .workOrderNo(WorkOrderUtil.generateWorkOrderNo())
                .reporterId(dto.getReporterId())
                .areaId(dto.getAreaId())
              .faultCategoryId(dto.getFaultCategoryId())
                .description(dto.getDescription())
                .status("pending_dispatch")
         .priority(dto.getPriority() != null ? dto.getPriority() : 1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .deleted(0)
             .build();

        workOrderMapper.insert(workOrder);
        dto.setId(workOrder.getId());
        dto.setWorkOrderNo(workOrder.getWorkOrderNo());
        dto.setStatus("pending_dispatch");
      return dto;
    }

    public WorkOrderDTO getWorkOrder(Long id) {
        WorkOrder workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) {
            throw new BusinessException("Work order not found");
        }

     return WorkOrderDTO.builder()
             .id(workOrder.getId())
            .workOrderNo(workOrder.getWorkOrderNo())
             .reporterId(workOrder.getReporterId())
          .areaId(workOrder.getAreaId())
             .faultCategoryId(workOrder.getFaultCategoryId())
                .description(workOrder.getDescription())
              .status(workOrder.getStatus())
                .assignedUserId(workOrder.getAssignedUserId())
                .assignedTeamId(workOrder.getAssignedTeamId())
             .priority(workOrder.getPriority())
                .startTime(workOrder.getStartTime())
              .completionTime(workOrder.getCompletionTime())
              .acceptanceTime(workOrder.getAcceptanceTime())
                .createdAt(workOrder.getCreatedAt())
             .build();
    }

    public IPage<WorkOrderDTO> listWorkOrders(String status, Long areaId, Long categoryId, Integer pageNum, Integer pageSize) {
        Page<WorkOrder> page = new Page<>(pageNum, pageSize);
        QueryWrapper<WorkOrder> wrapper = new QueryWrapper<WorkOrder>()
                .eq("deleted", 0);

        if (status != null) {
            wrapper.eq("status", status);
        }
        if (areaId != null) {
            wrapper.eq("area_id", areaId);
        }
        if (categoryId != null) {
            wrapper.eq("fault_category_id", categoryId);
        }

        IPage<WorkOrder> workOrderPage = workOrderMapper.selectPage(page, wrapper.orderByDesc("created_at"));
        return workOrderPage.convert(this::convertToDTO);
    }

    public void updateWorkOrderStatus(Long id, String newStatus, Long operatorId) {
        WorkOrder workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) {
            throw new BusinessException("Work order not found");
     }

    String oldStatus = workOrder.getStatus();
        workOrder.setStatus(newStatus);
        workOrder.setUpdatedAt(LocalDateTime.now());
    workOrderMapper.updateById(workOrder);

        WorkOrderStatusHistory history = WorkOrderStatusHistory.builder()
                .workOrderId(id)
             .oldStatus(oldStatus)
            .newStatus(newStatus)
                .operatorId(operatorId)
            .createdAt(LocalDateTime.now())
         .build();
        statusHistoryMapper.insert(history);
    }

    public void cancelWorkOrder(Long id, String reason) {
        WorkOrder workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) {
            throw new BusinessException("Work order not found");
        }

        if (!"pending_dispatch".equals(workOrder.getStatus())) {
            throw new BusinessException("Can only cancel pending work orders");
        }

        updateWorkOrderStatus(id, "closed", null);
    }

    public List<WorkOrderStatusHistory> getWorkOrderHistory(Long workOrderId) {
      return statusHistoryMapper.selectList(new QueryWrapper<WorkOrderStatusHistory>()
                .eq("work_order_id", workOrderId)
                .orderByAsc("created_at"));
    }

    private WorkOrderDTO convertToDTO(WorkOrder workOrder) {
        return WorkOrderDTO.builder()
            .id(workOrder.getId())
           .workOrderNo(workOrder.getWorkOrderNo())
                .reporterId(workOrder.getReporterId())
                .areaId(workOrder.getAreaId())
                .faultCategoryId(workOrder.getFaultCategoryId())
              .description(workOrder.getDescription())
                .status(workOrder.getStatus())
              .assignedUserId(workOrder.getAssignedUserId())
                .assignedTeamId(workOrder.getAssignedTeamId())
            .priority(workOrder.getPriority())
              .startTime(workOrder.getStartTime())
             .completionTime(workOrder.getCompletionTime())
                .acceptanceTime(workOrder.getAcceptanceTime())
         .createdAt(workOrder.getCreatedAt())
            .build();
    }
}
