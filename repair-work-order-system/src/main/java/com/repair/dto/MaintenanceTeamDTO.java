package com.repair.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceTeamDTO {
  private Long id;
    private String name;
  private Long leaderId;
    private String description;
    private Integer status;
    private List<Long> memberIds;
}
