package com.repair.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderDTO {
    private Long id;
    private String workOrderNo;
    private Long reporterId;
    private Long areaId;
    private Long faultCategoryId;
    private String description;
    private String status;
    private Long assignedUserId;
    private Long assignedTeamId;
    private Integer priority;
    private LocalDateTime startTime;
    private LocalDateTime completionTime;
    private LocalDateTime acceptanceTime;
    private LocalDateTime createdAt;
}
