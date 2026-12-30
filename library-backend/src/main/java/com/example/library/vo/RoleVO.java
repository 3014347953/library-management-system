package com.example.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@Schema(description = "角色信息（含权限 id 列表）")
public class RoleVO {

    private Long id;
    private String roleCode;
    private String roleName;
    private String description;

    @Schema(description = "已分配的权限 id 列表")
    private List<Long> permissionIds;
}
