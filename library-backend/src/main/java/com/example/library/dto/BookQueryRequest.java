package com.example.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "图书分页查询条件")
public class BookQueryRequest extends PageRequest {

    @Schema(description = "关键词（书名/作者/ISBN 模糊匹配）")
    private String keyword;

    @Schema(description = "分类 id")
    private Long categoryId;

    @Schema(description = "状态：1 在架，0 下架")
    private Integer status;
}
