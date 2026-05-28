package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.dto.AreaDTO;
import com.repair.entity.Area;
import com.repair.entity.WorkOrder;
import com.repair.exception.BusinessException;
import com.repair.mapper.AreaMapper;
import com.repair.mapper.WorkOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class AreaService {

    @Autowired
    private AreaMapper areaMapper;

    @Autowired
    private WorkOrderMapper workOrderMapper;

    public AreaDTO createArea(AreaDTO dto) {
        Area area = Area.builder()
                .name(dto.getName())
                .type(dto.getType())
                .parentId(dto.getParentId())
                .address(dto.getAddress())
                .contactPerson(dto.getContactPerson())
                .contactPhone(dto.getContactPhone())
                .notes(dto.getNotes())
                .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                .status(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .deleted(0)
                .build();

        areaMapper.insert(area);
        dto.setId(area.getId());
        return dto;
    }

    public AreaDTO updateArea(AreaDTO dto) {
        Area area = areaMapper.selectById(dto.getId());
        if (area == null) {
            throw new BusinessException("Area not found");
        }

        area.setName(dto.getName());
        area.setAddress(dto.getAddress());
        area.setContactPerson(dto.getContactPerson());
        area.setContactPhone(dto.getContactPhone());
        area.setNotes(dto.getNotes());
        area.setUpdatedAt(LocalDateTime.now());
        areaMapper.updateById(area);

        return dto;
    }

    public void deleteArea(Long id) {
        Area area = areaMapper.selectById(id);
        if (area == null) {
            throw new BusinessException("Area not found");
        }

        List<Area> subAreas = areaMapper.selectList(new QueryWrapper<Area>()
                .eq("parent_id", id)
                .eq("deleted", 0));
        if (!subAreas.isEmpty()) {
            throw new BusinessException("Cannot delete area with sub-areas");
        }

        long workOrderCount = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .eq("area_id", id)
                .eq("deleted", 0));
        if (workOrderCount > 0) {
            throw new BusinessException("Cannot delete area with associated work orders");
        }

        area.setDeleted(1);
        areaMapper.updateById(area);
    }

    public AreaDTO getArea(Long id) {
        Area area = areaMapper.selectById(id);
        if (area == null) {
            throw new BusinessException("Area not found");
        }

        return AreaDTO.builder()
                .id(area.getId())
                .name(area.getName())
                .type(area.getType())
                .parentId(area.getParentId())
                .address(area.getAddress())
                .contactPerson(area.getContactPerson())
                .contactPhone(area.getContactPhone())
                .notes(area.getNotes())
                .sortOrder(area.getSortOrder())
                .status(area.getStatus())
                .build();
    }

    public List<Area> getAreaTree() {
        return areaMapper.selectList(new QueryWrapper<Area>()
                .eq("deleted", 0)
                .orderByAsc("sort_order"));
    }

    public List<Area> searchAreas(String keyword) {
        return areaMapper.selectList(new QueryWrapper<Area>()
                .like("name", keyword)
                .or()
                .like("address", keyword)
                .eq("deleted", 0));
    }

    public List<Area> getAreasByBuilding(Long buildingId) {
        return areaMapper.selectList(new QueryWrapper<Area>()
                .eq("parent_id", buildingId)
                .eq("deleted", 0));
    }

    public void enableArea(Long id) {
        Area area = areaMapper.selectById(id);
        if (area == null) {
            throw new BusinessException("Area not found");
        }

        area.setStatus(1);
        areaMapper.updateById(area);
    }

    public void disableArea(Long id) {
        Area area = areaMapper.selectById(id);
        if (area == null) {
            throw new BusinessException("Area not found");
        }

        area.setStatus(0);
        areaMapper.updateById(area);
    }
}
