package com.onlinecourse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinecourse.entity.Lesson;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LessonMapper extends BaseMapper<Lesson> {
}
