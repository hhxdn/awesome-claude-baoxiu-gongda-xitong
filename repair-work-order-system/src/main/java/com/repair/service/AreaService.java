package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AreaService {

    @Autowired
    private AreaMapper areaMapper;
    @Autowired
    private WorkOrderMapper workOrderMapper;

    public Area createArea(Area area) {
        area.setSortOrder(area.getSortOrder() != null ? area.getSortOrder() : 0);
        area.setStatus(1);
        area.setCreatedAt(LocalDateTime.now());
        area.setUpdatedAt(LocalDateTime.now());
        area.setDeleted(0);
        areaMapper.insert(area);
        return area;
    }

    public Area updateArea(Area area) {
        Area existing = areaMapper.selectById(area.getId());
        if (existing == null) throw new BusinessException("Area not found");

        existing.setName(area.getName());
        if (area.getType() != null) existing.setType(area.getType());
        if (area.getParentId() != null) existing.setParentId(area.getParentId());
        if (area.getAddress() != null) existing.setAddress(area.getAddress());
        if (area.getContactPerson() != null) existing.setContactPerson(area.getContactPerson());
        if (area.getContactPhone() != null) existing.setContactPhone(area.getContactPhone());
        if (area.getNotes() != null) existing.setNotes(area.getNotes());
        existing.setUpdatedAt(LocalDateTime.now());
        areaMapper.updateById(existing);
        return existing;
    }

    public void deleteArea(Long id) {
        Area area = areaMapper.selectById(id);
        if (area == null) throw new BusinessException("Area not found");

        List<Area> subAreas = areaMapper.selectList(
                new QueryWrapper<Area>().eq("parent_id", id).eq("deleted", 0));
        if (!subAreas.isEmpty()) throw new BusinessException("Cannot delete area with sub-areas");

        long count = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .eq("area_id", id).eq("deleted", 0));
        if (count > 0) throw new BusinessException("Cannot delete area with associated work orders");

        area.setDeleted(1);
        areaMapper.updateById(area);
    }

    public void toggleArea(Long id) {
        Area area = areaMapper.selectById(id);
        if (area == null) throw new BusinessException("Area not found");
        area.setStatus(area.getStatus() == 1 ? 0 : 1);
        areaMapper.updateById(area);
    }

    public List<Area> getAreaTree() {
        List<Area> all = areaMapper.selectList(
                new QueryWrapper<Area>().eq("deleted", 0).orderByAsc("sort_order"));
        return buildTree(all, 0L);
    }

    private List<Area> buildTree(List<Area> all, Long parentId) {
        return all.stream()
                .filter(a -> Objects.equals(a.getParentId(), parentId))
                .peek(a -> a.setChildren(buildTree(all, a.getId())))
                .collect(Collectors.toList());
    }

    public List<Area> searchAreas(String keyword) {
        return areaMapper.selectList(new QueryWrapper<Area>()
                .and(w -> w.like("name", keyword).or().like("address", keyword))
                .eq("deleted", 0));
    }
}
