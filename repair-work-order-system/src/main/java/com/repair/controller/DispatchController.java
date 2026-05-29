package com.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.entity.DispatchRecord;
import com.repair.service.DispatchService;
import com.repair.vo.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/dispatch")
public class DispatchController {

    @Autowired
    private DispatchService dispatchService;

    @PostMapping("/manual")
    public ApiResponse<Void> manualDispatch(@RequestBody Map<String, Object> body) {
        Long workOrderId = Long.valueOf(body.get("workOrderId").toString());
        Long assignedUserId = body.get("assignedUserId") != null ?
                Long.valueOf(body.get("assignedUserId").toString()) : null;
        Long assignedTeamId = body.get("assignedTeamId") != null ?
                Long.valueOf(body.get("assignedTeamId").toString()) : null;
        Long operatorId = Long.valueOf(body.get("operatorId").toString());
        String remark = (String) body.get("remark");
        dispatchService.manualDispatch(workOrderId, assignedUserId, assignedTeamId, operatorId, remark);
        return ApiResponse.success(null);
    }

    @PostMapping("/intelligent")
    public ApiResponse<Void> intelligentDispatch(@RequestBody Map<String, Object> body) {
        Long workOrderId = Long.valueOf(body.get("workOrderId").toString());
        Long operatorId = Long.valueOf(body.get("operatorId").toString());
        dispatchService.intelligentDispatch(workOrderId, operatorId);
        return ApiResponse.success(null);
    }

    @PostMapping("/reassign")
    public ApiResponse<Void> reassign(@RequestBody Map<String, Object> body) {
        Long workOrderId = Long.valueOf(body.get("workOrderId").toString());
        Long assignedUserId = body.get("assignedUserId") != null ?
                Long.valueOf(body.get("assignedUserId").toString()) : null;
        Long assignedTeamId = body.get("assignedTeamId") != null ?
                Long.valueOf(body.get("assignedTeamId").toString()) : null;
        Long operatorId = Long.valueOf(body.get("operatorId").toString());
        String remark = (String) body.get("remark");
        dispatchService.reassign(workOrderId, assignedUserId, assignedTeamId, operatorId, remark);
        return ApiResponse.success(null);
    }

    @PostMapping("/batch")
    public ApiResponse<Void> batchDispatch(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Long> workOrderIds = (List<Long>) body.get("workOrderIds");
        Long assignedUserId = body.get("assignedUserId") != null ?
                Long.valueOf(body.get("assignedUserId").toString()) : null;
        Long assignedTeamId = body.get("assignedTeamId") != null ?
                Long.valueOf(body.get("assignedTeamId").toString()) : null;
        Long operatorId = Long.valueOf(body.get("operatorId").toString());
        dispatchService.batchDispatch(workOrderIds, assignedUserId, assignedTeamId, operatorId);
        return ApiResponse.success(null);
    }

    @GetMapping("/history")
    public ApiResponse<IPage<DispatchRecord>> getDispatchHistory(
            @RequestParam(required = false) Long workOrderId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ApiResponse.success(dispatchService.getDispatchHistory(workOrderId, pageNum, pageSize));
    }
}
