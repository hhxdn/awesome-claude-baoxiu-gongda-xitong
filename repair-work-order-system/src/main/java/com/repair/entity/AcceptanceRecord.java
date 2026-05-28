package com.repair.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("acceptance_record")
public class AcceptanceRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long workOrderId;
    private Long acceptorId;
    private String acceptanceStatus;
    private String rejectionReason;
    private LocalDateTime acceptanceTime;
    private LocalDateTime createdAt;
}
