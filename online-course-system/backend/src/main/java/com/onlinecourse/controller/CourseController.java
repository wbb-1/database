package com.onlinecourse.controller;

import com.onlinecourse.common.PageResult;
import com.onlinecourse.common.Result;
import com.onlinecourse.dto.ChapterDTO;
import com.onlinecourse.dto.CourseCreateRequest;
import com.onlinecourse.dto.CourseDTO;
import com.onlinecourse.security.SecurityUtils;
import com.onlinecourse.service.ChapterService;
import com.onlinecourse.service.CourseService;
import com.onlinecourse.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "课程管理")
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private ChapterService chapterService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Operation(summary = "创建课程(教师)")
    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Long> createCourse(@Valid @RequestBody CourseCreateRequest request) {
        Long id = courseService.createCourse(request);
        return Result.success(id);
    }

    @Operation(summary = "更新课程")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<Void> updateCourse(@PathVariable Long id, @Valid @RequestBody CourseCreateRequest request) {
        courseService.updateCourse(id, request);
        return Result.success();
    }

    @Operation(summary = "获取课程详情")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getCourseDetail(@PathVariable Long id) {
        CourseDTO course = courseService.getCourseDetail(id);
        List<ChapterDTO> chapters = chapterService.getCourseChapters(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("course", course);
        result.put("chapters", chapters);
        
        // 检查是否已报名
        if (SecurityUtils.getCurrentUserId() != null) {
            result.put("enrolled", enrollmentService.isEnrolled(id));
        }
        
        return Result.success(result);
    }

    @Operation(summary = "获取已发布课程列表(公开)")
    @GetMapping("/public")
    public Result<PageResult<CourseDTO>> getPublishedCourses(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(courseService.getPublishedCourses(categoryId, keyword, page, size));
    }

    @Operation(summary = "获取我的课程(教师)")
    @GetMapping("/my")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<PageResult<CourseDTO>> getMyCourses(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long teacherId = SecurityUtils.getCurrentUserId();
        return Result.success(courseService.getTeacherCourses(teacherId, status, page, size));
    }

    @Operation(summary = "获取待审核课程(管理员)")
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<CourseDTO>> getPendingCourses(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(courseService.getPendingCourses(page, size));
    }

    @Operation(summary = "审核课程(管理员)")
    @PostMapping("/{id}/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> auditCourse(
            @PathVariable Long id,
            @RequestParam Boolean approved,
            @RequestParam(required = false) String comment) {
        courseService.auditCourse(id, approved, comment);
        return Result.success();
    }

    @Operation(summary = "删除课程")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        courseService.removeById(id);
        return Result.success();
    }
}
