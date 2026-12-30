package com.example.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "图书分类")
public class CategoryVO {

    private Long id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
}
