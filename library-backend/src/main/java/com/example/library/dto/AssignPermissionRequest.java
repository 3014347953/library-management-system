package com.example.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "分配权限请求")
public class AssignPermissionRequest {

    @NotNull(message = "角色 id 不能为空")
    @Schema(description = "角色 id")
    private Long roleId;

    @NotEmpty(message = "权限 id 列表不能为空")
    @Schema(description = "权限 id 列表")
    private List<Long> permissionIds;
}
