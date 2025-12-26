package com.onlinecourse.controller;

import com.onlinecourse.common.PageResult;
import com.onlinecourse.common.Result;
import com.onlinecourse.dto.CourseDTO;
import com.onlinecourse.entity.Category;
import com.onlinecourse.service.CategoryService;
import com.onlinecourse.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "公开接口")
@RestController
@RequestMapping("/api/public")
public class PublicController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private CategoryService categoryService;

    @Operation(summary = "获取课程列表")
    @GetMapping("/courses")
    public Result<PageResult<CourseDTO>> getCourses(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(courseService.getPublishedCourses(categoryId, keyword, page, size));
    }

    @Operation(summary = "获取课程详情")
    @GetMapping("/courses/{id}")
    public Result<CourseDTO> getCourseDetail(@PathVariable Long id) {
        return Result.success(courseService.getCourseDetail(id));
    }

    @Operation(summary = "获取分类列表")
    @GetMapping("/categories")
    public Result<List<Category>> getCategories() {
        return Result.success(categoryService.getAllCategories());
    }
}
