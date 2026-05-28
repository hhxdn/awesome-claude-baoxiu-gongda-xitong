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
@TableName("work_order_status_history")
public class WorkOrderStatusHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long workOrderId;
    private String oldStatus;
    private String newStatus;
    private Long operatorId;
    private String remark;
    private LocalDateTime createdAt;
}
