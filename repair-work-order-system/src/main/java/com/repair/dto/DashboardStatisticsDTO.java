package com.repair.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatisticsDTO {
    private Long totalWorkOrders;
    private Long pendingCount;
    private Long inProgressCount;
    private Long completedCount;
    private Double averageResolutionTime;
    private Double averageSatisfactionRating;
}
