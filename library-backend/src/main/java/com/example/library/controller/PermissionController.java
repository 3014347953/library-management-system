package com.example.library.controller;

import com.example.library.common.result.Result;
import com.example.library.service.PermissionService;
import com.example.library.vo.PermissionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 权限控制器
 */
@Tag(name = "权限管理")
@RestController
@RequestMapping("/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @Operation(summary = "查询全部权限（供角色分配）")
    @GetMapping
    @PreAuthorize("hasAuthority('permission:list')")
    public Result<List<PermissionVO>> list() {
        return Result.success(permissionService.list());
    }
}
