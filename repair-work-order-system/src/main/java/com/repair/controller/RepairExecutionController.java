package com.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.dto.WorkOrderDTO;
import com.repair.service.RepairExecutionService;
import com.repair.vo.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/repair")
public class RepairExecutionController {

    @Autowired
    private RepairExecutionService repairExecutionService;

    @PostMapping("/{workOrderId}/accept")
    public ApiResponse<Void> acceptWorkOrder(@PathVariable Long workOrderId,
                                              @RequestBody Map<String, Object> body) {
        Long repairerId = Long.valueOf(body.get("repairerId").toString());
        repairExecutionService.acceptWorkOrder(workOrderId, repairerId);
        return ApiResponse.success(null);
    }

    @PostMapping("/{workOrderId}/reject")
    public ApiResponse<Void> rejectWorkOrder(@PathVariable Long workOrderId,
                                              @RequestBody Map<String, Object> body) {
        Long repairerId = Long.valueOf(body.get("repairerId").toString());
        String reason = (String) body.get("reason");
        repairExecutionService.rejectWorkOrder(workOrderId, repairerId, reason);
        return ApiResponse.success(null);
    }

    @PostMapping("/{workOrderId}/start")
    public ApiResponse<Void> startRepair(@PathVariable Long workOrderId,
                                          @RequestBody Map<String, Object> body) {
        Long repairerId = Long.valueOf(body.get("repairerId").toString());
        repairExecutionService.startRepair(workOrderId, repairerId);
        return ApiResponse.success(null);
    }

    @PostMapping("/{workOrderId}/progress")
    public ApiResponse<Void> updateProgress(@PathVariable Long workOrderId,
                                             @RequestBody Map<String, Object> body) {
        Long repairerId = Long.valueOf(body.get("repairerId").toString());
        String note = (String) body.get("note");
        String photoUrl = (String) body.get("photoUrl");
        repairExecutionService.updateProgress(workOrderId, repairerId, note, photoUrl);
        return ApiResponse.success(null);
    }

    @PostMapping("/{workOrderId}/complete")
    public ApiResponse<Void> completeRepair(@PathVariable Long workOrderId,
                                             @RequestBody Map<String, Object> body) {
        Long repairerId = Long.valueOf(body.get("repairerId").toString());
        String note = (String) body.get("note");
        repairExecutionService.completeRepair(workOrderId, repairerId, note);
        return ApiResponse.success(null);
    }

    @PostMapping("/{workOrderId}/support")
    public ApiResponse<Void> requestSupport(@PathVariable Long workOrderId,
                                             @RequestBody Map<String, Object> body) {
        Long repairerId = Long.valueOf(body.get("repairerId").toString());
        String reason = (String) body.get("reason");
        repairExecutionService.requestSupport(workOrderId, repairerId, reason);
        return ApiResponse.success(null);
    }

    @GetMapping("/my-orders")
    public ApiResponse<IPage<WorkOrderDTO>> getMyWorkOrders(
            @RequestParam Long repairerId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ApiResponse.success(repairExecutionService.getMyWorkOrders(repairerId, status, pageNum, pageSize));
    }

    @PostMapping("/availability")
    public ApiResponse<Void> toggleAvailability(@RequestBody Map<String, Object> body) {
        Long repairerId = Long.valueOf(body.get("repairerId").toString());
        Boolean available = (Boolean) body.get("available");
        repairExecutionService.toggleAvailability(repairerId, available);
        return ApiResponse.success(null);
    }

    @GetMapping("/statistics/{repairerId}")
    public ApiResponse<Map<String, Object>> getRepairerStatistics(@PathVariable Long repairerId) {
        return ApiResponse.success(repairExecutionService.getRepairerStatistics(repairerId));
    }
}
