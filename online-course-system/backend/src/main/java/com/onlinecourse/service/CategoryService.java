package com.onlinecourse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.onlinecourse.entity.Category;
import com.onlinecourse.mapper.CategoryMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService extends ServiceImpl<CategoryMapper, Category> {

    public List<Category> getAllCategories() {
        return this.list(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSortOrder));
    }

    public List<Category> getRootCategories() {
        return this.list(new LambdaQueryWrapper<Category>()
                .isNull(Category::getParentId)
                .orderByAsc(Category::getSortOrder));
    }

    public List<Category> getSubCategories(Long parentId) {
        return this.list(new LambdaQueryWrapper<Category>()
                .eq(Category::getParentId, parentId)
                .orderByAsc(Category::getSortOrder));
    }

    public Long createCategory(String name, Long parentId, Integer sortOrder) {
        Category category = new Category();
        category.setName(name);
        category.setParentId(parentId);
        category.setSortOrder(sortOrder != null ? sortOrder : 0);
        this.save(category);
        return category.getId();
    }

    public void updateCategory(Long id, String name, Integer sortOrder) {
        Category category = this.getById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        category.setName(name);
        if (sortOrder != null) {
            category.setSortOrder(sortOrder);
        }
        this.updateById(category);
    }
}
