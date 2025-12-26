package com.onlinecourse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.onlinecourse.dto.ChapterDTO;
import com.onlinecourse.dto.LessonDTO;
import com.onlinecourse.entity.Chapter;
import com.onlinecourse.entity.LearningProgress;
import com.onlinecourse.entity.Lesson;
import com.onlinecourse.mapper.ChapterMapper;
import com.onlinecourse.mapper.LearningProgressMapper;
import com.onlinecourse.mapper.LessonMapper;
import com.onlinecourse.security.SecurityUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChapterService extends ServiceImpl<ChapterMapper, Chapter> {

    @Autowired
    private LessonMapper lessonMapper;

    @Autowired
    private LearningProgressMapper learningProgressMapper;

    public List<ChapterDTO> getCourseChapters(Long courseId) {
        List<Chapter> chapters = this.list(new LambdaQueryWrapper<Chapter>()
                .eq(Chapter::getCourseId, courseId)
                .orderByAsc(Chapter::getSortOrder));

        List<Lesson> lessons = lessonMapper.selectList(new LambdaQueryWrapper<Lesson>()
                .eq(Lesson::getCourseId, courseId)
                .orderByAsc(Lesson::getSortOrder));

        // 获取当前用户的学习进度
        Map<Long, LearningProgress> progressMap = null;
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId != null) {
            List<LearningProgress> progressList = learningProgressMapper.selectList(
                    new LambdaQueryWrapper<LearningProgress>()
                            .eq(LearningProgress::getStudentId, currentUserId)
                            .eq(LearningProgress::getCourseId, courseId));
            progressMap = progressList.stream()
                    .collect(Collectors.toMap(LearningProgress::getLessonId, p -> p));
        }

        Map<Long, LearningProgress> finalProgressMap = progressMap;
        Map<Long, List<LessonDTO>> lessonMap = lessons.stream()
                .map(lesson -> {
                    LessonDTO dto = new LessonDTO();
                    BeanUtils.copyProperties(lesson, dto);
                    if (finalProgressMap != null && finalProgressMap.containsKey(lesson.getId())) {
                        LearningProgress progress = finalProgressMap.get(lesson.getId());
                        dto.setCompleted(progress.getCompleted());
                        dto.setLastPosition(progress.getLastPosition());
                    } else {
                        dto.setCompleted(false);
                        dto.setLastPosition(0);
                    }
                    return dto;
                })
                .collect(Collectors.groupingBy(LessonDTO::getChapterId));

        return chapters.stream()
                .map(chapter -> {
                    ChapterDTO dto = new ChapterDTO();
                    BeanUtils.copyProperties(chapter, dto);
                    dto.setLessons(lessonMap.getOrDefault(chapter.getId(), List.of()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public Long createChapter(Long courseId, String title, String description, Integer sortOrder) {
        Chapter chapter = new Chapter();
        chapter.setCourseId(courseId);
        chapter.setTitle(title);
        chapter.setDescription(description);
        chapter.setSortOrder(sortOrder != null ? sortOrder : 0);
        this.save(chapter);
        return chapter.getId();
    }

    public void updateChapter(Long id, String title, String description, Integer sortOrder) {
        Chapter chapter = this.getById(id);
        if (chapter == null) {
            throw new RuntimeException("章节不存在");
        }
        chapter.setTitle(title);
        chapter.setDescription(description);
        if (sortOrder != null) {
            chapter.setSortOrder(sortOrder);
        }
        this.updateById(chapter);
    }
}
