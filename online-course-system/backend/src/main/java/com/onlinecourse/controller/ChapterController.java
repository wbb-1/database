package com.onlinecourse.controller;

import com.onlinecourse.common.Result;
import com.onlinecourse.dto.ChapterDTO;
import com.onlinecourse.service.ChapterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "章节管理")
@RestController
@RequestMapping("/api/chapters")
public class ChapterController {

    @Autowired
    private ChapterService chapterService;

    @Operation(summary = "获取课程章节")
    @GetMapping("/course/{courseId}")
    public Result<List<ChapterDTO>> getCourseChapters(@PathVariable Long courseId) {
        return Result.success(chapterService.getCourseChapters(courseId));
    }

    @Operation(summary = "创建章节(教师)")
    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Long> createChapter(
            @RequestParam Long courseId,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Integer sortOrder) {
        Long id = chapterService.createChapter(courseId, title, description, sortOrder);
        return Result.success(id);
    }

    @Operation(summary = "更新章节(教师)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> updateChapter(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Integer sortOrder) {
        chapterService.updateChapter(id, title, description, sortOrder);
        return Result.success();
    }

    @Operation(summary = "删除章节(教师)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Void> deleteChapter(@PathVariable Long id) {
        chapterService.removeById(id);
        return Result.success();
    }
}
