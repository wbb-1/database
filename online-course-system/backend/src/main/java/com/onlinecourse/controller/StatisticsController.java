package com.onlinecourse.controller;

import com.onlinecourse.common.Result;
import com.onlinecourse.security.SecurityUtils;
import com.onlinecourse.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "统计报表")
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @Operation(summary = "管理员仪表盘")
    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getAdminDashboard() {
        return Result.success(statisticsService.getAdminDashboard());
    }

    @Operation(summary = "教师仪表盘")
    @GetMapping("/teacher/dashboard")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Map<String, Object>> getTeacherDashboard() {
        Long teacherId = SecurityUtils.getCurrentUserId();
        return Result.success(statisticsService.getTeacherDashboard(teacherId));
    }

    @Operation(summary = "课程统计")
    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<Map<String, Object>> getCourseStatistics(@PathVariable Long courseId) {
        return Result.success(statisticsService.getCourseStatistics(courseId));
    }

    @Operation(summary = "系统概览统计")
    @GetMapping("/overview")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getOverview() {
        return Result.success(statisticsService.getOverview());
    }

    @Operation(summary = "课程报名统计")
    @GetMapping("/enrollments")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> getEnrollmentStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(statisticsService.getEnrollmentStats(startDate, endDate));
    }

    @Operation(summary = "学习情况统计")
    @GetMapping("/learning")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<?> getLearningStats() {
        return Result.success(statisticsService.getLearningStats());
    }

    @Operation(summary = "活跃度统计")
    @GetMapping("/activity")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getActivityStats() {
        return Result.success(statisticsService.getActivityStats());
    }
}
