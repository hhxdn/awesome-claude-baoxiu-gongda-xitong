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
@TableName("dispatch_record")
public class DispatchRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long workOrderId;
    private Long assignedUserId;
    private Long assignedTeamId;
    private String dispatchType;
    private String dispatchNotes;
    private Long dispatcherId;
    private LocalDateTime dispatchTime;
    private LocalDateTime createdAt;
}
