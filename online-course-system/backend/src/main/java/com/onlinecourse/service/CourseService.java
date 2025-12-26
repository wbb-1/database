package com.onlinecourse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.onlinecourse.common.PageResult;
import com.onlinecourse.dto.CourseCreateRequest;
import com.onlinecourse.dto.CourseDTO;
import com.onlinecourse.entity.Category;
import com.onlinecourse.entity.Course;
import com.onlinecourse.entity.User;
import com.onlinecourse.mapper.CategoryMapper;
import com.onlinecourse.mapper.CourseMapper;
import com.onlinecourse.mapper.UserMapper;
import com.onlinecourse.security.SecurityUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService extends ServiceImpl<CourseMapper, Course> {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Long createCourse(CourseCreateRequest request) {
        Course course = new Course();
        BeanUtils.copyProperties(request, course);
        course.setTeacherId(SecurityUtils.getCurrentUserId());
        course.setStatus("PENDING");
        course.setEnrollCount(0);
        course.setViewCount(0);
        this.save(course);
        return course.getId();
    }

    public void updateCourse(Long id, CourseCreateRequest request) {
        Course course = this.getById(id);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        
        // 检查权限
        if (!SecurityUtils.isAdmin() && !course.getTeacherId().equals(SecurityUtils.getCurrentUserId())) {
            throw new RuntimeException("无权修改此课程");
        }
        
        BeanUtils.copyProperties(request, course);
        course.setStatus("PENDING"); // 修改后需要重新审核
        this.updateById(course);
    }

    public CourseDTO getCourseDetail(Long id) {
        Course course = this.getById(id);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        
        // 增加浏览次数
        course.setViewCount(course.getViewCount() + 1);
        this.updateById(course);
        
        return convertToDTO(course);
    }

    public PageResult<CourseDTO> getPublishedCourses(Long categoryId, String keyword, Integer page, Integer size) {
        Page<Course> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(Course::getStatus, "PUBLISHED");
        if (categoryId != null) {
            wrapper.eq(Course::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Course::getTitle, keyword)
                    .or().like(Course::getDescription, keyword));
        }
        wrapper.orderByDesc(Course::getEnrollCount);
        
        Page<Course> result = this.page(pageParam, wrapper);
        List<CourseDTO> dtoList = result.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return PageResult.of(dtoList, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public PageResult<CourseDTO> getTeacherCourses(Long teacherId, String status, Integer page, Integer size) {
        Page<Course> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(Course::getTeacherId, teacherId);
        if (StringUtils.hasText(status)) {
            wrapper.eq(Course::getStatus, status);
        }
        wrapper.orderByDesc(Course::getCreateTime);
        
        Page<Course> result = this.page(pageParam, wrapper);
        List<CourseDTO> dtoList = result.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return PageResult.of(dtoList, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public PageResult<CourseDTO> getPendingCourses(Integer page, Integer size) {
        Page<Course> pageParam = new Page<>(page, size);
        Page<Course> result = this.page(pageParam, new LambdaQueryWrapper<Course>()
                .eq(Course::getStatus, "PENDING")
                .orderByAsc(Course::getCreateTime));
        
        List<CourseDTO> dtoList = result.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return PageResult.of(dtoList, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public void auditCourse(Long id, Boolean approved, String comment) {
        Course course = this.getById(id);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        course.setStatus(approved ? "PUBLISHED" : "REJECTED");
        course.setAuditComment(comment);
        this.updateById(course);
    }

    private CourseDTO convertToDTO(Course course) {
        CourseDTO dto = new CourseDTO();
        BeanUtils.copyProperties(course, dto);
        
        // 获取教师信息
        User teacher = userMapper.selectById(course.getTeacherId());
        if (teacher != null) {
            dto.setTeacherName(teacher.getRealName() != null ? teacher.getRealName() : teacher.getUsername());
        }
        
        // 获取分类信息
        Category category = categoryMapper.selectById(course.getCategoryId());
        if (category != null) {
            dto.setCategoryName(category.getName());
        }
        
        if (course.getCreateTime() != null) {
            dto.setCreateTime(course.getCreateTime().format(formatter));
        }
        
        return dto;
    }
}
