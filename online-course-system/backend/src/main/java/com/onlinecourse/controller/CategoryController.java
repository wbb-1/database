package com.onlinecourse.controller;

import com.onlinecourse.common.Result;
import com.onlinecourse.entity.Category;
import com.onlinecourse.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "课程分类管理")
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Operation(summary = "获取所有分类(公开)")
    @GetMapping
    public Result<List<Category>> getAllCategories() {
        return Result.success(categoryService.getAllCategories());
    }

    @Operation(summary = "获取一级分类")
    @GetMapping("/root")
    public Result<List<Category>> getRootCategories() {
        return Result.success(categoryService.getRootCategories());
    }

    @Operation(summary = "获取子分类")
    @GetMapping("/{parentId}/children")
    public Result<List<Category>> getSubCategories(@PathVariable Long parentId) {
        return Result.success(categoryService.getSubCategories(parentId));
    }

    @Operation(summary = "创建分类(管理员)")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> createCategory(
            @RequestParam String name,
            @RequestParam(required = false) Long parentId,
            @RequestParam(required = false) Integer sortOrder) {
        Long id = categoryService.createCategory(name, parentId, sortOrder);
        return Result.success(id);
    }

    @Operation(summary = "更新分类(管理员)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateCategory(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(required = false) Integer sortOrder) {
        categoryService.updateCategory(id, name, sortOrder);
        return Result.success();
    }

    @Operation(summary = "删除分类(管理员)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.success();
    }
}
