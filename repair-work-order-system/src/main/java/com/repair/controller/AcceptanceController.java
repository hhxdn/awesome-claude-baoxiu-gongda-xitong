package com.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.entity.Evaluation;
import com.repair.service.AcceptanceEvaluationService;
import com.repair.vo.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/acceptance")
public class AcceptanceController {

    @Autowired
    private AcceptanceEvaluationService acceptanceEvaluationService;

    @PostMapping("/{workOrderId}/accept")
    public ApiResponse<Void> acceptWorkOrder(@PathVariable Long workOrderId,
                                              @RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        String note = (String) body.get("note");
        acceptanceEvaluationService.acceptWorkOrder(workOrderId, userId, note);
        return ApiResponse.success(null);
    }

    @PostMapping("/{workOrderId}/reject")
    public ApiResponse<Void> rejectWorkOrder(@PathVariable Long workOrderId,
                                              @RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        String reason = (String) body.get("reason");
        acceptanceEvaluationService.rejectWorkOrder(workOrderId, userId, reason);
        return ApiResponse.success(null);
    }

    @PostMapping("/evaluation")
    public ApiResponse<Void> submitEvaluation(@RequestBody Map<String, Object> body) {
        Long workOrderId = Long.valueOf(body.get("workOrderId").toString());
        Long userId = Long.valueOf(body.get("userId").toString());
        Integer rating = (Integer) body.get("rating");
        Integer timelinessRating = body.get("timelinessRating") != null ?
                (Integer) body.get("timelinessRating") : null;
        Integer qualityRating = body.get("qualityRating") != null ?
                (Integer) body.get("qualityRating") : null;
        Integer attitudeRating = body.get("attitudeRating") != null ?
                (Integer) body.get("attitudeRating") : null;
        String comment = (String) body.get("comment");
        Boolean anonymous = body.get("anonymous") != null ? (Boolean) body.get("anonymous") : false;
        acceptanceEvaluationService.submitEvaluation(workOrderId, userId, rating,
                timelinessRating, qualityRating, attitudeRating, comment, anonymous);
        return ApiResponse.success(null);
    }

    @GetMapping("/evaluations")
    public ApiResponse<IPage<Evaluation>> getEvaluations(
            @RequestParam(required = false) Long workOrderId,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return ApiResponse.success(acceptanceEvaluationService.getEvaluations(
                workOrderId, userId, pageNum, pageSize));
    }

    @GetMapping("/statistics")
    public ApiResponse<Map<String, Object>> getEvaluationStatistics(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long teamId) {
        return ApiResponse.success(acceptanceEvaluationService.getEvaluationStatistics(userId, teamId));
    }
}
