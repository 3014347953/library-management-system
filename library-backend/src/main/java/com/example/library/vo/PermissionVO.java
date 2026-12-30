package com.example.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "权限信息")
public class PermissionVO {

    private Long id;
    private String permissionCode;
    private String permissionName;
    private String resourceType;
    private String description;
}
