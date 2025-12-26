package com.onlinecourse.controller;

import com.onlinecourse.common.PageResult;
import com.onlinecourse.common.Result;
import com.onlinecourse.dto.CourseDTO;
import com.onlinecourse.entity.Enrollment;
import com.onlinecourse.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "报名管理")
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    @Autowired
    private EnrollmentService enrollmentService;

    @Operation(summary = "报名课程(学生)")
    @PostMapping("/enroll/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<Void> enrollCourse(@PathVariable Long courseId) {
        try {
            enrollmentService.enrollCourse(courseId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "获取我报名的课程(学生)")
    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<PageResult<CourseDTO>> getMyEnrolledCourses(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(enrollmentService.getMyEnrolledCourses(page, size));
    }

    @Operation(summary = "获取课程报名列表(教师)")
    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public Result<List<Enrollment>> getCourseEnrollments(@PathVariable Long courseId) {
        return Result.success(enrollmentService.getCourseEnrollments(courseId));
    }

    @Operation(summary = "检查是否已报名")
    @GetMapping("/check/{courseId}")
    public Result<Boolean> checkEnrolled(@PathVariable Long courseId) {
        return Result.success(enrollmentService.isEnrolled(courseId));
    }
}
