package com.example.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户分页查询条件")
public class UserQueryRequest extends PageRequest {

    @Schema(description = "关键词（用户名/昵称模糊匹配）")
    private String keyword;

    @Schema(description = "状态：1 启用，0 禁用")
    private Integer status;
}
