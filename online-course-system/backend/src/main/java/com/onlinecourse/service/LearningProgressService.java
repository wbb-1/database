package com.onlinecourse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.onlinecourse.entity.Enrollment;
import com.onlinecourse.entity.LearningProgress;
import com.onlinecourse.entity.Lesson;
import com.onlinecourse.mapper.EnrollmentMapper;
import com.onlinecourse.mapper.LearningProgressMapper;
import com.onlinecourse.mapper.LessonMapper;
import com.onlinecourse.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LearningProgressService extends ServiceImpl<LearningProgressMapper, LearningProgress> {

    @Autowired
    private LessonMapper lessonMapper;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    public void updateProgress(Long lessonId, Integer position, Boolean completed) {
        Long studentId = SecurityUtils.getCurrentUserId();
        Lesson lesson = lessonMapper.selectById(lessonId);
        if (lesson == null) {
            throw new RuntimeException("课时不存在");
        }

        LearningProgress progress = this.getOne(new LambdaQueryWrapper<LearningProgress>()
                .eq(LearningProgress::getStudentId, studentId)
                .eq(LearningProgress::getLessonId, lessonId));

        if (progress == null) {
            progress = new LearningProgress();
            progress.setStudentId(studentId);
            progress.setCourseId(lesson.getCourseId());
            progress.setLessonId(lessonId);
            progress.setStudyDuration(0);
        }

        progress.setLastPosition(position);
        progress.setLastStudyTime(LocalDateTime.now());
        if (completed != null && completed) {
            progress.setCompleted(true);
        }

        this.saveOrUpdate(progress);

        // 更新课程整体进度
        updateCourseProgress(lesson.getCourseId(), studentId);
    }

    private void updateCourseProgress(Long courseId, Long studentId) {
        // 计算课程完成进度
        long totalLessons = lessonMapper.selectCount(new LambdaQueryWrapper<Lesson>()
                .eq(Lesson::getCourseId, courseId));
        
        if (totalLessons == 0) return;

        long completedLessons = this.count(new LambdaQueryWrapper<LearningProgress>()
                .eq(LearningProgress::getStudentId, studentId)
                .eq(LearningProgress::getCourseId, courseId)
                .eq(LearningProgress::getCompleted, true));

        int progress = (int) (completedLessons * 100 / totalLessons);

        Enrollment enrollment = enrollmentMapper.selectOne(new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getStudentId, studentId)
                .eq(Enrollment::getCourseId, courseId));

        if (enrollment != null) {
            enrollment.setProgress(progress);
            if (progress >= 100 && enrollment.getCompleteTime() == null) {
                enrollment.setCompleteTime(LocalDateTime.now());
            }
            enrollmentMapper.updateById(enrollment);
        }
    }

    public List<LearningProgress> getCourseProgress(Long courseId) {
        Long studentId = SecurityUtils.getCurrentUserId();
        return this.list(new LambdaQueryWrapper<LearningProgress>()
                .eq(LearningProgress::getStudentId, studentId)
                .eq(LearningProgress::getCourseId, courseId));
    }
}
