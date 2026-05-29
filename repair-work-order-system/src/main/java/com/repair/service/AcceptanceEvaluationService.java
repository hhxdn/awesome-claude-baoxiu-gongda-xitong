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
import java.util.*;

@Slf4j
@Service
public class AcceptanceEvaluationService {

    @Autowired
    private WorkOrderMapper workOrderMapper;
    @Autowired
    private AcceptanceRecordMapper acceptanceRecordMapper;
    @Autowired
    private EvaluationMapper evaluationMapper;
    @Autowired
    private NotificationService notificationService;

    @Transactional
    public void acceptWorkOrder(Long workOrderId, Long acceptorId, String note) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) throw new BusinessException("Work order not found");
        if (!"pending_acceptance".equals(workOrder.getStatus())) {
            throw new BusinessException("Work order is not pending acceptance");
        }

        workOrder.setStatus("completed");
        workOrder.setAcceptanceTime(LocalDateTime.now());
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        AcceptanceRecord record = AcceptanceRecord.builder()
                .workOrderId(workOrderId).acceptorId(acceptorId)
                .acceptanceStatus("accepted").acceptanceNotes(note)
                .acceptanceTime(LocalDateTime.now()).createdAt(LocalDateTime.now()).build();
        acceptanceRecordMapper.insert(record);

        if (workOrder.getAssignedUserId() != null) {
            notificationService.sendNotification(workOrder.getAssignedUserId(),
                    "工单验收通过", "工单 " + workOrder.getWorkOrderNo() + " 已通过验收",
                    "acceptance", workOrderId, "in_app");
        }
    }

    @Transactional
    public void rejectWorkOrder(Long workOrderId, Long acceptorId, String reason) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) throw new BusinessException("Work order not found");
        if (!"pending_acceptance".equals(workOrder.getStatus())) {
            throw new BusinessException("Work order is not pending acceptance");
        }

        workOrder.setStatus("in_progress");
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        AcceptanceRecord record = AcceptanceRecord.builder()
                .workOrderId(workOrderId).acceptorId(acceptorId)
                .acceptanceStatus("rejected").rejectionReason(reason)
                .acceptanceTime(LocalDateTime.now()).createdAt(LocalDateTime.now()).build();
        acceptanceRecordMapper.insert(record);

        if (workOrder.getAssignedUserId() != null) {
            notificationService.sendNotification(workOrder.getAssignedUserId(),
                    "工单验收未通过", "工单 " + workOrder.getWorkOrderNo() + " 验收未通过: " + reason,
                    "acceptance", workOrderId, "in_app");
        }
    }

    @Transactional
    public void submitEvaluation(Long workOrderId, Long userId, Integer rating,
                                  Integer timelinessRating, Integer qualityRating,
                                  Integer attitudeRating, String comment, Boolean anonymous) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) throw new BusinessException("Work order not found");
        if (!"completed".equals(workOrder.getStatus())) {
            throw new BusinessException("Work order is not completed, cannot evaluate");
        }

        Evaluation evaluation = Evaluation.builder()
                .workOrderId(workOrderId).evaluatorId(userId)
                .rating(rating).timelinessRating(timelinessRating)
                .qualityRating(qualityRating).attitudeRating(attitudeRating)
                .comments(comment).isAnonymous(anonymous ? 1 : 0)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();
        evaluationMapper.insert(evaluation);
    }

    public IPage<Evaluation> getEvaluations(Long workOrderId, Long userId,
                                             Integer pageNum, Integer pageSize) {
        Page<Evaluation> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Evaluation> wrapper = new QueryWrapper<>();
        if (workOrderId != null) wrapper.eq("work_order_id", workOrderId);
        if (userId != null) wrapper.eq("evaluator_id", userId);
        return evaluationMapper.selectPage(page, wrapper.orderByDesc("created_at"));
    }

    public Map<String, Object> getEvaluationStatistics(Long userId, Long teamId) {
        Map<String, Object> stats = new HashMap<>();

        QueryWrapper<Evaluation> wrapper = new QueryWrapper<>();
        if (userId != null) wrapper.eq("evaluator_id", userId);

        List<Evaluation> evaluations = evaluationMapper.selectList(wrapper);
        double avgRating = evaluations.stream().mapToInt(Evaluation::getRating).average().orElse(0.0);
        double avgTimeliness = evaluations.stream()
                .filter(e -> e.getTimelinessRating() != null)
                .mapToInt(Evaluation::getTimelinessRating).average().orElse(0.0);
        double avgQuality = evaluations.stream()
                .filter(e -> e.getQualityRating() != null)
                .mapToInt(Evaluation::getQualityRating).average().orElse(0.0);
        double avgAttitude = evaluations.stream()
                .filter(e -> e.getAttitudeRating() != null)
                .mapToInt(Evaluation::getAttitudeRating).average().orElse(0.0);

        stats.put("totalEvaluations", evaluations.size());
        stats.put("averageRating", Math.round(avgRating * 100.0) / 100.0);
        stats.put("averageTimeliness", Math.round(avgTimeliness * 100.0) / 100.0);
        stats.put("averageQuality", Math.round(avgQuality * 100.0) / 100.0);
        stats.put("averageAttitude", Math.round(avgAttitude * 100.0) / 100.0);

        // Rating distribution
        Map<Integer, Long> distribution = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            final int r = i;
            distribution.put(i, evaluations.stream().filter(e -> e.getRating() == r).count());
        }
        stats.put("ratingDistribution", distribution);

        return stats;
    }
}
