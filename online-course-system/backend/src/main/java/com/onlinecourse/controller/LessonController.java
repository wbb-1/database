package com.onlinecourse.controller;

import com.onlinecourse.common.Result;
import com.onlinecourse.dto.LessonDTO;
import com.onlinecourse.service.LessonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "课时管理")
@RestController
@RequestMapping("/api/lessons")
public class LessonController {

    @Autowired
    private LessonService lessonService;

    @Operation(summary = "获取课时详情")
    @GetMapping("/{id}")
    public Result<LessonDTO> getLessonDetail(@PathVariable Long id) {
        return Result.success(lessonService.getLessonDetail(id));
    }

    @Operation(summary = "创建课时(教师)")
    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Long> createLesson(
            @RequestParam Long chapterId,
            @RequestParam Long courseId,
            @RequestParam String title,
            @RequestParam String resourceType,
            @RequestParam String resourceUrl,
            @RequestParam(required = false) Integer duration,
            @RequestParam(required = false) Integer sortOrder) {
        Long id = lessonService.createLesson(chapterId, courseId, title, resourceType, resourceUrl, duration, sortOrder);
        return Result.success(id);
    }

    @Operation(summary = "更新课时(教师)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> updateLesson(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam String resourceType,
            @RequestParam String resourceUrl,
            @RequestParam(required = false) Integer duration,
            @RequestParam(required = false) Integer sortOrder) {
        lessonService.updateLesson(id, title, resourceType, resourceUrl, duration, sortOrder);
        return Result.success();
    }

    @Operation(summary = "删除课时(教师)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> deleteLesson(@PathVariable Long id) {
        lessonService.removeById(id);
        return Result.success();
    }
}
