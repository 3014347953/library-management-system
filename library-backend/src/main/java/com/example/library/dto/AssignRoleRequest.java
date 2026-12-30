package com.example.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "分配角色请求")
public class AssignRoleRequest {

    @NotNull(message = "用户 id 不能为空")
    @Schema(description = "用户 id")
    private Long userId;

    @NotEmpty(message = "角色 id 列表不能为空")
    @Schema(description = "角色 id 列表")
    private List<Long> roleIds;
}
