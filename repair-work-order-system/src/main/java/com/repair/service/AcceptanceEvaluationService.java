package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.entity.AcceptanceRecord;
import com.repair.entity.Evaluation;
import com.repair.entity.WorkOrder;
import com.repair.exception.BusinessException;
import com.repair.mapper.AcceptanceRecordMapper;
import com.repair.mapper.EvaluationMapper;
import com.repair.mapper.WorkOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class AcceptanceEvaluationService {

    @Autowired
    private WorkOrderMapper workOrderMapper;

    @Autowired
    private AcceptanceRecordMapper acceptanceRecordMapper;

    @Autowired
    private EvaluationMapper evaluationMapper;

    public void acceptWorkOrder(Long workOrderId, Long acceptorId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
            throw new BusinessException("Work order not found");
        }

        workOrder.setStatus("completed");
      workOrder.setAcceptanceTime(LocalDateTime.now());
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        AcceptanceRecord record = AcceptanceRecord.builder()
                .workOrderId(workOrderId)
             .acceptorId(acceptorId)
          .acceptanceStatus("accepted")
                .acceptanceTime(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();
        acceptanceRecordMapper.insert(record);
    }

  public void rejectWorkOrder(Long workOrderId, String reason, Long acceptorId) {
        WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
            throw new BusinessException("Work order not found");
        }

        workOrder.setStatus("in_progress");
        workOrder.setUpdatedAt(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

      AcceptanceRecord record = AcceptanceRecord.builder()
                .workOrderId(workOrderId)
           .acceptorId(acceptorId)
          .acceptanceStatus("rejected")
                .rejectionReason(reason)
          .acceptanceTime(LocalDateTime.now())
             .createdAt(LocalDateTime.now())
                .build();
        acceptanceRecordMapper.insert(record);
    }

    public void submitEvaluation(Long workOrderId, Integer rating, Integer timelinessRating, Integer qualityRating, Integer attitudeRating, String comments, Long evaluatorId, Integer isAnonymous) {
     WorkOrder workOrder = workOrderMapper.selectById(workOrderId);
        if (workOrder == null) {
            throw new BusinessException("Work order not found");
        }

        Evaluation evaluation = Evaluation.builder()
             .workOrderId(workOrderId)
                .evaluatorId(evaluatorId)
                .rating(rating)
                .timelinessRating(timelinessRating)
                .qualityRating(qualityRating)
         .attitudeRating(attitudeRating)
                .comments(comments)
                .isAnonymous(isAnonymous)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

      evaluationMapper.insert(evaluation);
    }

    public Evaluation getEvaluation(Long workOrderId) {
        return evaluationMapper.selectOne(new QueryWrapper<Evaluation>()
                .eq("work_order_id", workOrderId));
    }

    public Double getAverageRating(Long userId) {
        return null;
    }
}
