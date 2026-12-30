package com.example.library.controller;

import com.example.library.common.result.Result;
import com.example.library.dto.AssignPermissionRequest;
import com.example.library.dto.RoleRequest;
import com.example.library.service.RoleService;
import com.example.library.vo.RoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器：增删改查、分配权限
 */
@Tag(name = "角色管理")
@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "查询全部角色（含权限 id）")
    @GetMapping
    @PreAuthorize("hasAuthority('role:list')")
    public Result<List<RoleVO>> list() {
        return Result.success(roleService.list());
    }

    @Operation(summary = "查询角色详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('role:list')")
    public Result<RoleVO> getById(@PathVariable Long id) {
        return Result.success(roleService.getById(id));
    }

    @Operation(summary = "新增角色")
    @PostMapping
    @PreAuthorize("hasAuthority('role:create')")
    public Result<Void> create(@Valid @RequestBody RoleRequest request) {
        roleService.create(request);
        return Result.success();
    }

    @Operation(summary = "更新角色")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('role:update')")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody RoleRequest request) {
        roleService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('role:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.success();
    }

    @Operation(summary = "为角色分配权限")
    @PutMapping("/assign-permissions")
    @PreAuthorize("hasAuthority('role:assignPermission')")
    public Result<Void> assignPermissions(@Valid @RequestBody AssignPermissionRequest request) {
        roleService.assignPermissions(request);
        return Result.success();
    }
}
