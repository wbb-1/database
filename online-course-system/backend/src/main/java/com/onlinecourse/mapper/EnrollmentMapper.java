package com.onlinecourse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinecourse.entity.Enrollment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnrollmentMapper extends BaseMapper<Enrollment> {
}
