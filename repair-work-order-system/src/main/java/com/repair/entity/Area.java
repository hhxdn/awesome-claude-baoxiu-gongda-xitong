package com.repair.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("area")
public class Area {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String type;
    private Long parentId;
    private String address;
    private String contactPerson;
    private String contactPhone;
    private String notes;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;

    @TableField(exist = false)
    private List<Area> children;
}
