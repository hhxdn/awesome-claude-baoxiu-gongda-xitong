package com.repair.controller;

import com.repair.entity.Area;
import com.repair.service.AreaService;
import com.repair.vo.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/areas")
public class AreaController {

    @Autowired
    private AreaService areaService;

    @GetMapping
    public ApiResponse<List<Area>> getAreaTree() {
        return ApiResponse.success(areaService.getAreaTree());
    }

    @GetMapping("/search")
    public ApiResponse<List<Area>> searchAreas(@RequestParam String keyword) {
        return ApiResponse.success(areaService.searchAreas(keyword));
    }

    @PostMapping
    public ApiResponse<Area> createArea(@RequestBody Area area) {
        return ApiResponse.success(areaService.createArea(area));
    }

    @PutMapping("/{id}")
    public ApiResponse<Area> updateArea(@PathVariable Long id, @RequestBody Area area) {
        area.setId(id);
        return ApiResponse.success(areaService.updateArea(area));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteArea(@PathVariable Long id) {
        areaService.deleteArea(id);
        return ApiResponse.success(null);
    }

    @PutMapping("/{id}/toggle")
    public ApiResponse<Void> toggleArea(@PathVariable Long id) {
        areaService.toggleArea(id);
        return ApiResponse.success(null);
    }
}
