package com.onlinecourse.controller;

import com.onlinecourse.common.Result;
import com.onlinecourse.entity.LearningProgress;
import com.onlinecourse.service.LearningProgressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "学习进度")
@RestController
@RequestMapping("/api/progress")
public class LearningProgressController {

    @Autowired
    private LearningProgressService learningProgressService;

    @Operation(summary = "更新学习进度(学生)")
    @PostMapping("/update")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<Void> updateProgress(
            @RequestParam Long lessonId,
            @RequestParam Integer position,
            @RequestParam(required = false) Boolean completed) {
        learningProgressService.updateProgress(lessonId, position, completed);
        return Result.success();
    }

    @Operation(summary = "获取课程学习进度(学生)")
    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<List<LearningProgress>> getCourseProgress(@PathVariable Long courseId) {
        return Result.success(learningProgressService.getCourseProgress(courseId));
    }
}
