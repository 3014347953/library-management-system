package com.example.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "图书信息（含分类名）")
public class BookVO {

    private Long id;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private Long categoryId;
    private String categoryName;
    private Integer totalStock;
    private Integer availableStock;
    private BigDecimal price;
    private String description;
    private String coverUrl;
    private Integer status;
    private LocalDateTime createdAt;
}
