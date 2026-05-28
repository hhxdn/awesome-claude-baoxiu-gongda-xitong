package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.entity.OperationLog;
import com.repair.mapper.OperationLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class AuditLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    public void recordOperation(Long operatorId, String operatorName, String operationType, String resourceType, Long resourceId, String oldValue, String newValue, String ipAddress) {
        OperationLog log = OperationLog.builder()
                .operatorId(operatorId)
                .operatorName(operatorName)
                .operationType(operationType)
            .resourceType(resourceType)
          .resourceId(resourceId)
           .oldValue(oldValue)
                .newValue(newValue)
                .ipAddress(ipAddress)
       .operationTime(LocalDateTime.now())
                .build();

        operationLogMapper.insert(log);
    }

    public List<OperationLog> getOperationLogs(String resourceType, Long operatorId) {
        QueryWrapper<OperationLog> wrapper = new QueryWrapper<>();
        if (resourceType != null) {
          wrapper.eq("resource_type", resourceType);
        }
        if (operatorId != null) {
            wrapper.eq("operator_id", operatorId);
        }
      return operationLogMapper.selectList(wrapper.orderByDesc("operation_time"));
    }

    public List<OperationLog> getOperationLogsByResource(String resourceType, Long resourceId) {
        return operationLogMapper.selectList(new QueryWrapper<OperationLog>()
            .eq("resource_type", resourceType)
                .eq("resource_id", resourceId)
           .orderByDesc("operation_time"));
    }
}
