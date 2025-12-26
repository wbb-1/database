package com.onlinecourse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinecourse.entity.Question;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface QuestionMapper extends BaseMapper<Question> {
}
