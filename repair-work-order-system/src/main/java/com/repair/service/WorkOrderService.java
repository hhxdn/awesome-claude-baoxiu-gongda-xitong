package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.repair.dto.WorkOrderDTO;
import com.repair.entity.*;
import com.repair.exception.BusinessException;
import com.repair.mapper.*;
import com.repair.util.WorkOrderUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class WorkOrderService {

    @Autowired
    private WorkOrderMapper workOrderMapper;
    @Autowired
    private WorkOrderStatusHistoryMapper statusHistoryMapper;
    @Autowired
    private WorkOrderAttachmentMapper attachmentMapper;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private AreaMapper areaMapper;
    @Autowired
    private FaultCategoryMapper faultCategoryMapper;
    @Autowired
    private UserMapper userMapper;

    @Transactional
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

        // Save attachments
        if (dto.getAttachmentUrls() != null && !dto.getAttachmentUrls().isEmpty()) {
            for (String url : dto.getAttachmentUrls()) {
                WorkOrderAttachment attachment = WorkOrderAttachment.builder()
                        .workOrderId(workOrder.getId())
                        .fileUrl(url)
                        .createdAt(LocalDateTime.now())
                        .build();
                attachmentMapper.insert(attachment);
            }
        }

        // Record status history
        recordStatusHistory(workOrder.getId(), null, "pending_dispatch", dto.getReporterId());

        // Notify admins
        sendNewWorkOrderNotification(workOrder);

        dto.setId(workOrder.getId());
        dto.setWorkOrderNo(workOrder.getWorkOrderNo());
        dto.setStatus("pending_dispatch");
        dto.setCreatedAt(workOrder.getCreatedAt());
        return dto;
    }

    public WorkOrderDTO getWorkOrder(Long id) {
        WorkOrder workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) {
            throw new BusinessException("Work order not found");
        }

        WorkOrderDTO dto = convertToDTO(workOrder);
        // Enrich with area and category names
        Area area = areaMapper.selectById(workOrder.getAreaId());
        FaultCategory category = faultCategoryMapper.selectById(workOrder.getFaultCategoryId());
        User reporter = userMapper.selectById(workOrder.getReporterId());
        User assignedUser = workOrder.getAssignedUserId() != null ?
                userMapper.selectById(workOrder.getAssignedUserId()) : null;

        dto.setAreaName(area != null ? area.getName() : null);
        dto.setCategoryName(category != null ? category.getName() : null);
        dto.setReporterName(reporter != null ? reporter.getRealName() : null);
        dto.setAssignedUserName(assignedUser != null ? assignedUser.getRealName() : null);

        // Load attachments
        List<WorkOrderAttachment> attachments = attachmentMapper.selectList(
                new QueryWrapper<WorkOrderAttachment>().eq("work_order_id", id));
        dto.setAttachmentUrls(attachments.stream().map(WorkOrderAttachment::getFileUrl)
                .collect(Collectors.toList()));

        return dto;
    }

    public IPage<WorkOrderDTO> listWorkOrders(String status, Long areaId, Long categoryId,
                                               Long reporterId, Long assignedUserId, String keyword,
                                               Integer pageNum, Integer pageSize) {
        Page<WorkOrder> page = new Page<>(pageNum, pageSize);
        QueryWrapper<WorkOrder> wrapper = new QueryWrapper<WorkOrder>().eq("deleted", 0);

        if (status != null && !status.isEmpty()) wrapper.eq("status", status);
        if (areaId != null) wrapper.eq("area_id", areaId);
        if (categoryId != null) wrapper.eq("fault_category_id", categoryId);
        if (reporterId != null) wrapper.eq("reporter_id", reporterId);
        if (assignedUserId != null) wrapper.eq("assigned_user_id", assignedUserId);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("work_order_no", keyword).or().like("description", keyword));
        }

        IPage<WorkOrder> workOrderPage = workOrderMapper.selectPage(page, wrapper.orderByDesc("created_at"));
        return workOrderPage.convert(this::convertToDTO);
    }

    @Transactional
    public WorkOrderDTO updateWorkOrder(WorkOrderDTO dto) {
        WorkOrder workOrder = workOrderMapper.selectById(dto.getId());
        if (workOrder == null) throw new BusinessException("Work order not found");
        if (!"pending_dispatch".equals(workOrder.getStatus())) {
            throw new BusinessException("Can only modify pending work orders");
        }

        if (dto.getAreaId() != null) workOrder.setAreaId(dto.getAreaId());
        if (dto.getFaultCategoryId() != null) workOrder.setFaultCategoryId(dto.getFaultCategoryId());
        if (dto.getDescription() != null) workOrder.setDescription(dto.getDescription());
        if (dto.getPriority() != null) workOrder.setPriority(dto.getPriority());
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        return convertToDTO(workOrder);
    }

    @Transactional
    public void updateWorkOrderStatus(Long id, String newStatus, Long operatorId) {
        WorkOrder workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) throw new BusinessException("Work order not found");

        String oldStatus = workOrder.getStatus();
        workOrder.setStatus(newStatus);
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        recordStatusHistory(id, oldStatus, newStatus, operatorId);

        // Send notification
        if (operatorId != null) {
            notificationService.sendNotification(workOrder.getReporterId(),
                    "工单状态更新", "工单 " + workOrder.getWorkOrderNo() + " 状态变更为: " + newStatus,
                    "status_change", id, "in_app");
        }
    }

    @Transactional
    public void cancelWorkOrder(Long id, String reason) {
        WorkOrder workOrder = workOrderMapper.selectById(id);
        if (workOrder == null) throw new BusinessException("Work order not found");
        if (!"pending_dispatch".equals(workOrder.getStatus())) {
            throw new BusinessException("Can only cancel pending work orders");
        }
        updateWorkOrderStatus(id, "cancelled", workOrder.getReporterId());
    }

    public List<WorkOrderStatusHistory> getWorkOrderHistory(Long workOrderId) {
        return statusHistoryMapper.selectList(new QueryWrapper<WorkOrderStatusHistory>()
                .eq("work_order_id", workOrderId).orderByAsc("created_at"));
    }

    public String exportWorkOrders(String status, Long areaId, Long categoryId) {
        StringBuilder sb = new StringBuilder();
        sb.append("工单号,状态,报修人,区域,故障分类,描述,优先级,创建时间\n");
        QueryWrapper<WorkOrder> wrapper = new QueryWrapper<WorkOrder>().eq("deleted", 0);
        if (status != null) wrapper.eq("status", status);
        if (areaId != null) wrapper.eq("area_id", areaId);
        if (categoryId != null) wrapper.eq("fault_category_id", categoryId);
        List<WorkOrder> orders = workOrderMapper.selectList(wrapper.orderByDesc("created_at"));
        for (WorkOrder wo : orders) {
            sb.append(String.format("%s,%s,%d,%d,%d,%s,%d,%s\n",
                    wo.getWorkOrderNo(), wo.getStatus(), wo.getReporterId(),
                    wo.getAreaId(), wo.getFaultCategoryId(),
                    wo.getDescription() != null ? wo.getDescription().replace(",", "，") : "",
                    wo.getPriority(), wo.getCreatedAt()));
        }
        return sb.toString();
    }

    public Map<String, Object> getStatisticsOverview() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalWorkOrders", workOrderMapper.selectCount(new QueryWrapper<WorkOrder>().eq("deleted", 0)));
        stats.put("pendingCount", workOrderMapper.selectCount(new QueryWrapper<WorkOrder>().eq("status", "pending_dispatch").eq("deleted", 0)));
        stats.put("dispatchedCount", workOrderMapper.selectCount(new QueryWrapper<WorkOrder>().eq("status", "dispatched").eq("deleted", 0)));
        stats.put("inProgressCount", workOrderMapper.selectCount(new QueryWrapper<WorkOrder>().in("status", Arrays.asList("accepted", "in_progress")).eq("deleted", 0)));
        stats.put("pendingAcceptanceCount", workOrderMapper.selectCount(new QueryWrapper<WorkOrder>().eq("status", "pending_acceptance").eq("deleted", 0)));
        stats.put("completedCount", workOrderMapper.selectCount(new QueryWrapper<WorkOrder>().eq("status", "completed").eq("deleted", 0)));
        stats.put("closedCount", workOrderMapper.selectCount(new QueryWrapper<WorkOrder>().eq("status", "closed").eq("deleted", 0)));
        return stats;
    }

    private void recordStatusHistory(Long workOrderId, String oldStatus, String newStatus, Long operatorId) {
        WorkOrderStatusHistory history = WorkOrderStatusHistory.builder()
                .workOrderId(workOrderId).oldStatus(oldStatus).newStatus(newStatus)
                .operatorId(operatorId).createdAt(LocalDateTime.now()).build();
        statusHistoryMapper.insert(history);
    }

    private void sendNewWorkOrderNotification(WorkOrder workOrder) {
        // Find admin users and notify them
        List<User> admins = userMapper.selectList(new QueryWrapper<User>().eq("role_id", 1));
        for (User admin : admins) {
            notificationService.sendNotification(admin.getId(),
                    "新工单待派单", "新工单 " + workOrder.getWorkOrderNo() + " 已创建，请尽快派单",
                    "new_work_order", workOrder.getId(), "in_app");
        }
    }

    private WorkOrderDTO convertToDTO(WorkOrder workOrder) {
        return WorkOrderDTO.builder()
                .id(workOrder.getId()).workOrderNo(workOrder.getWorkOrderNo())
                .reporterId(workOrder.getReporterId()).areaId(workOrder.getAreaId())
                .faultCategoryId(workOrder.getFaultCategoryId()).description(workOrder.getDescription())
                .status(workOrder.getStatus()).assignedUserId(workOrder.getAssignedUserId())
                .assignedTeamId(workOrder.getAssignedTeamId()).priority(workOrder.getPriority())
                .startTime(workOrder.getStartTime()).completionTime(workOrder.getCompletionTime())
                .acceptanceTime(workOrder.getAcceptanceTime()).createdAt(workOrder.getCreatedAt())
                .build();
    }
}
