package com.example.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "角色请求")
public class RoleRequest {

    @NotBlank(message = "角色编码不能为空")
    @Schema(description = "角色编码", example = "LIBRARIAN")
    private String roleCode;

    @NotBlank(message = "角色名称不能为空")
    @Schema(description = "角色名称", example = "图书管理员")
    private String roleName;

    @Schema(description = "描述")
    private String description;
}
