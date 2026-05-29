package com.repair.controller;

import com.repair.service.StatisticsService;
import com.repair.vo.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> getDashboardStatistics() {
        return ApiResponse.success(statisticsService.getDashboardStatistics());
    }

    @GetMapping("/category-analysis")
    public ApiResponse<Map<String, Object>> getCategoryAnalysis(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ApiResponse.success(statisticsService.getCategoryAnalysis(startDate, endDate));
    }

    @GetMapping("/area-analysis")
    public ApiResponse<Map<String, Object>> getAreaAnalysis(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ApiResponse.success(statisticsService.getAreaAnalysis(startDate, endDate));
    }

    @GetMapping("/personnel-workload")
    public ApiResponse<Map<String, Object>> getPersonnelWorkload(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ApiResponse.success(statisticsService.getPersonnelWorkload(startDate, endDate));
    }

    @GetMapping("/time-analysis")
    public ApiResponse<Map<String, Object>> getTimeAnalysis(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ApiResponse.success(statisticsService.getTimeAnalysis(startDate, endDate));
    }

    @GetMapping("/response-time")
    public ApiResponse<Map<String, Object>> getResponseTimeAnalysis(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ApiResponse.success(statisticsService.getResponseTimeAnalysis(startDate, endDate));
    }

    @GetMapping("/satisfaction")
    public ApiResponse<Map<String, Object>> getSatisfactionAnalysis(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ApiResponse.success(statisticsService.getSatisfactionAnalysis(startDate, endDate));
    }

    @GetMapping("/export/excel")
    public ApiResponse<String> exportExcelReport(
            @RequestParam String reportType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ApiResponse.success(statisticsService.exportExcelReport(reportType, startDate, endDate));
    }

    @GetMapping("/period-comparison")
    public ApiResponse<Map<String, Object>> getPeriodComparison(
            @RequestParam String period1Start,
            @RequestParam String period1End,
            @RequestParam String period2Start,
            @RequestParam String period2End) {
        return ApiResponse.success(statisticsService.getPeriodComparison(
                period1Start, period1End, period2Start, period2End));
    }
}
