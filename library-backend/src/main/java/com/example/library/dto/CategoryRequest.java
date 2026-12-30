package com.example.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "图书分类请求")
public class CategoryRequest {

    @NotBlank(message = "分类名称不能为空")
    @Schema(description = "分类名称", example = "计算机")
    private String name;

    @Schema(description = "描述")
    private String description;
}
