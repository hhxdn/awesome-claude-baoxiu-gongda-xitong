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
@TableName("evaluation")
public class Evaluation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long workOrderId;
    private Long evaluatorId;
  private Integer rating;
    private Integer timelinessRating;
    private Integer qualityRating;
    private Integer attitudeRating;
    private String comments;
    private Integer isAnonymous;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
