package com.onlinecourse.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.onlinecourse.dto.LessonDTO;
import com.onlinecourse.entity.Lesson;
import com.onlinecourse.mapper.LessonMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class LessonService extends ServiceImpl<LessonMapper, Lesson> {

    public Long createLesson(Long chapterId, Long courseId, String title, 
                             String resourceType, String resourceUrl, Integer duration, Integer sortOrder) {
        Lesson lesson = new Lesson();
        lesson.setChapterId(chapterId);
        lesson.setCourseId(courseId);
        lesson.setTitle(title);
        lesson.setResourceType(resourceType);
        lesson.setResourceUrl(resourceUrl);
        lesson.setDuration(duration);
        lesson.setSortOrder(sortOrder != null ? sortOrder : 0);
        this.save(lesson);
        return lesson.getId();
    }

    public void updateLesson(Long id, String title, String resourceType, 
                            String resourceUrl, Integer duration, Integer sortOrder) {
        Lesson lesson = this.getById(id);
        if (lesson == null) {
            throw new RuntimeException("课时不存在");
        }
        lesson.setTitle(title);
        lesson.setResourceType(resourceType);
        lesson.setResourceUrl(resourceUrl);
        lesson.setDuration(duration);
        if (sortOrder != null) {
            lesson.setSortOrder(sortOrder);
        }
        this.updateById(lesson);
    }

    public LessonDTO getLessonDetail(Long id) {
        Lesson lesson = this.getById(id);
        if (lesson == null) {
            throw new RuntimeException("课时不存在");
        }
        LessonDTO dto = new LessonDTO();
        BeanUtils.copyProperties(lesson, dto);
        return dto;
    }
}
