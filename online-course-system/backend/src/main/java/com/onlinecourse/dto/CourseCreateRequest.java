package com.onlinecourse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class CourseCreateRequest {
    @NotBlank(message = "课程标题不能为空")
    private String title;
    
    @NotBlank(message = "课程描述不能为空")
    private String description;
    
    private String coverImage;
    
    @NotNull(message = "课程分类不能为空")
    private Long categoryId;
    
    @NotNull(message = "课程价格不能为空")
    private BigDecimal price;
}
