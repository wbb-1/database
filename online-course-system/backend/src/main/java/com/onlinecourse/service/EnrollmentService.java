package com.onlinecourse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.onlinecourse.common.PageResult;
import com.onlinecourse.dto.CourseDTO;
import com.onlinecourse.entity.Course;
import com.onlinecourse.entity.Enrollment;
import com.onlinecourse.mapper.CourseMapper;
import com.onlinecourse.mapper.EnrollmentMapper;
import com.onlinecourse.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EnrollmentService extends ServiceImpl<EnrollmentMapper, Enrollment> {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private CourseService courseService;

    @Transactional
    public void enrollCourse(Long courseId) {
        Long studentId = SecurityUtils.getCurrentUserId();
        
        // 检查是否已报名
        if (this.count(new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getStudentId, studentId)
                .eq(Enrollment::getCourseId, courseId)) > 0) {
            throw new RuntimeException("您已报名此课程");
        }
        
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        
        if (!"PUBLISHED".equals(course.getStatus())) {
            throw new RuntimeException("该课程暂不开放报名");
        }
        
        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setCourseId(courseId);
        enrollment.setPaidAmount(course.getPrice());
        enrollment.setPaymentStatus("PAID"); // 模拟支付成功
        enrollment.setProgress(0);
        enrollment.setEnrollTime(LocalDateTime.now());
        this.save(enrollment);
        
        // 更新课程报名人数
        course.setEnrollCount(course.getEnrollCount() + 1);
        courseMapper.updateById(course);
    }

    public boolean isEnrolled(Long courseId) {
        Long studentId = SecurityUtils.getCurrentUserId();
        return this.count(new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getStudentId, studentId)
                .eq(Enrollment::getCourseId, courseId)) > 0;
    }

    public PageResult<CourseDTO> getMyEnrolledCourses(Integer page, Integer size) {
        Long studentId = SecurityUtils.getCurrentUserId();
        
        Page<Enrollment> pageParam = new Page<>(page, size);
        Page<Enrollment> result = this.page(pageParam, new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getStudentId, studentId)
                .orderByDesc(Enrollment::getEnrollTime));
        
        List<CourseDTO> courses = result.getRecords().stream()
                .map(e -> {
                    CourseDTO course = courseService.getCourseDetail(e.getCourseId());
                    // 设置学习进度
                    course.setProgress(e.getProgress());
                    return course;
                })
                .collect(Collectors.toList());
        
        return PageResult.of(courses, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public List<Enrollment> getCourseEnrollments(Long courseId) {
        return this.list(new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getCourseId, courseId)
                .orderByDesc(Enrollment::getEnrollTime));
    }

    public void updateProgress(Long courseId, Integer progress) {
        Long studentId = SecurityUtils.getCurrentUserId();
        Enrollment enrollment = this.getOne(new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getStudentId, studentId)
                .eq(Enrollment::getCourseId, courseId));
        
        if (enrollment != null) {
            enrollment.setProgress(progress);
            if (progress >= 100 && enrollment.getCompleteTime() == null) {
                enrollment.setCompleteTime(LocalDateTime.now());
            }
            this.updateById(enrollment);
        }
    }
}
