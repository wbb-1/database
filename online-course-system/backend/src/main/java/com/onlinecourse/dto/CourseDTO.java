package com.onlinecourse.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CourseDTO {
    private Long id;
    private String title;
    private String description;
    private String coverImage;
    private Long categoryId;
    private String categoryName;
    private BigDecimal price;
    private String status;
    private Long teacherId;
    private String teacherName;
    private Integer enrollCount;
    private Integer viewCount;
    private String createTime;
    private Integer progress; // 学习进度百分比
}
