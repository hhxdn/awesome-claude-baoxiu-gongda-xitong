package com.repair.dto;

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
public class WorkOrderDTO {
    private Long id;
    private String workOrderNo;
    private Long reporterId;
    private String reporterName;
    private Long areaId;
    private String areaName;
    private Long faultCategoryId;
    private String categoryName;
    private String description;
    private String status;
    private Long assignedUserId;
    private String assignedUserName;
    private Long assignedTeamId;
    private Integer priority;
    private LocalDateTime startTime;
    private LocalDateTime completionTime;
    private LocalDateTime acceptanceTime;
    private LocalDateTime createdAt;
    private List<String> attachmentUrls;
}
