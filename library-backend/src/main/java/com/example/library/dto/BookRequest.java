package com.example.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "图书请求")
public class BookRequest {

    @NotBlank(message = "ISBN 不能为空")
    @Schema(description = "ISBN", example = "9787111213826")
    private String isbn;

    @NotBlank(message = "书名不能为空")
    @Schema(description = "书名", example = "深入理解计算机系统")
    private String title;

    @NotBlank(message = "作者不能为空")
    @Schema(description = "作者", example = "Randal E. Bryant")
    private String author;

    @Schema(description = "出版社", example = "机械工业出版社")
    private String publisher;

    @NotNull(message = "分类不能为空")
    @Schema(description = "分类 id", example = "1")
    private Long categoryId;

    @NotNull(message = "馆藏数量不能为空")
    @Min(value = 0, message = "馆藏数量不能小于 0")
    @Schema(description = "馆藏总数", example = "5")
    private Integer totalStock;

    @Schema(description = "价格", example = "139.00")
    private BigDecimal price;

    @Schema(description = "简介")
    private String description;

    @Schema(description = "封面图 URL")
    private String coverUrl;

    @Schema(description = "状态：1 在架，0 下架", example = "1")
    private Integer status = 1;
}
