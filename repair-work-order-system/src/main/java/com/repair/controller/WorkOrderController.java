package com.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.dto.WorkOrderDTO;
import com.repair.entity.WorkOrderStatusHistory;
import com.repair.service.WorkOrderService;
import com.repair.vo.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/work-orders")
public class WorkOrderController {

    @Autowired
    private WorkOrderService workOrderService;

    @PostMapping
    public ApiResponse<WorkOrderDTO> createWorkOrder(@RequestBody WorkOrderDTO dto) {
        return ApiResponse.success(workOrderService.createWorkOrder(dto));
    }

    @GetMapping("/{id}")
    public ApiResponse<WorkOrderDTO> getWorkOrder(@PathVariable Long id) {
        return ApiResponse.success(workOrderService.getWorkOrder(id));
    }

    @GetMapping
    public ApiResponse<IPage<WorkOrderDTO>> listWorkOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long reporterId,
            @RequestParam(required = false) Long assignedUserId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ApiResponse.success(workOrderService.listWorkOrders(status, areaId, categoryId,
                reporterId, assignedUserId, keyword, pageNum, pageSize));
    }

    @PutMapping("/{id}")
    public ApiResponse<WorkOrderDTO> updateWorkOrder(@PathVariable Long id, @RequestBody WorkOrderDTO dto) {
        dto.setId(id);
        return ApiResponse.success(workOrderService.updateWorkOrder(dto));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Void> cancelWorkOrder(@PathVariable Long id, @RequestBody Map<String, String> body) {
        workOrderService.cancelWorkOrder(id, body.get("reason"));
        return ApiResponse.success(null);
    }

    @GetMapping("/{id}/history")
    public ApiResponse<List<WorkOrderStatusHistory>> getWorkOrderHistory(@PathVariable Long id) {
        return ApiResponse.success(workOrderService.getWorkOrderHistory(id));
    }

    @PostMapping("/{id}/status")
    public ApiResponse<Void> updateWorkOrderStatus(@PathVariable Long id,
                                                    @RequestBody Map<String, Object> body) {
        String newStatus = (String) body.get("status");
        Long operatorId = body.get("operatorId") != null ?
                Long.valueOf(body.get("operatorId").toString()) : null;
        workOrderService.updateWorkOrderStatus(id, newStatus, operatorId);
        return ApiResponse.success(null);
    }

    @GetMapping("/export")
    public ApiResponse<String> exportWorkOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) Long categoryId) {
        return ApiResponse.success(workOrderService.exportWorkOrders(status, areaId, categoryId));
    }

    @GetMapping("/statistics/overview")
    public ApiResponse<Map<String, Object>> getStatisticsOverview() {
        return ApiResponse.success(workOrderService.getStatisticsOverview());
    }
}
