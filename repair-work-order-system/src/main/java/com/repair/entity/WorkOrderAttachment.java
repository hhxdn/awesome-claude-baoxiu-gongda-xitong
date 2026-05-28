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
@TableName("work_order_attachment")
public class WorkOrderAttachment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long workOrderId;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private Long uploadedBy;
    private LocalDateTime createdAt;
}
