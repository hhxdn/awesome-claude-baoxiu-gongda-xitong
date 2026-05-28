package com.repair.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AreaDTO {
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
}
