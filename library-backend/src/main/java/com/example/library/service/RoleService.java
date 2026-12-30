package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.common.constants.RoleConstants;
import com.example.library.common.exception.BusinessException;
import com.example.library.common.result.ResultCode;
import com.example.library.dto.AssignPermissionRequest;
import com.example.library.dto.RoleRequest;
import com.example.library.entity.SysRole;
import com.example.library.entity.SysRolePermission;
import com.example.library.entity.SysUserRole;
import com.example.library.mapper.SysPermissionMapper;
import com.example.library.mapper.SysRoleMapper;
import com.example.library.mapper.SysRolePermissionMapper;
import com.example.library.mapper.SysUserRoleMapper;
import com.example.library.vo.RoleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色管理服务
 */
@Service
@RequiredArgsConstructor
public class RoleService {

    private final SysRoleMapper roleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysPermissionMapper permissionMapper;

    /**
     * 查询全部角色（含权限 id 列表）
     */
    public List<RoleVO> list() {
        List<SysRole> roles = roleMapper.selectList(
                new LambdaQueryWrapper<SysRole>().orderByAsc(SysRole::getId));
        return roles.stream().map(this::toRoleVO).collect(Collectors.toList());
    }

    /**
     * 查询单个角色
     */
    public RoleVO getById(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.ROLE_NOT_FOUND);
        }
        return toRoleVO(role);
    }

    /**
     * 新增角色
     */
    public void create(RoleRequest request) {
        Long count = roleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, request.getRoleCode()));
        if (count != null && count > 0) {
            throw new BusinessException("角色编码已存在");
        }
        SysRole role = new SysRole();
        role.setRoleCode(request.getRoleCode());
        role.setRoleName(request.getRoleName());
        role.setDescription(request.getDescription());
        roleMapper.insert(role);
    }

    /**
     * 更新角色
     */
    public void update(Long id, RoleRequest request) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.ROLE_NOT_FOUND);
        }
        if (request.getRoleCode() != null) {
            role.setRoleCode(request.getRoleCode());
        }
        if (request.getRoleName() != null) {
            role.setRoleName(request.getRoleName());
        }
        role.setDescription(request.getDescription());
        roleMapper.updateById(role);
    }

    /**
     * 删除角色（有用户使用时不允许删除；不允许删除超级管理员）
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.ROLE_NOT_FOUND);
        }
        if (RoleConstants.SUPER_ADMIN.equals(role.getRoleCode())) {
            throw new BusinessException("不允许删除超级管理员角色");
        }
        Long userCount = userRoleMapper.selectCount(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getRoleId, id));
        if (userCount != null && userCount > 0) {
            throw new BusinessException("该角色下仍有用户，无法删除");
        }
        roleMapper.deleteById(id);
        rolePermissionMapper.delete(
                new LambdaQueryWrapper<SysRolePermission>().eq(SysRolePermission::getRoleId, id));
    }

    /**
     * 为角色分配权限
     */
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(AssignPermissionRequest request) {
        SysRole role = roleMapper.selectById(request.getRoleId());
        if (role == null) {
            throw new BusinessException(ResultCode.ROLE_NOT_FOUND);
        }
        // 校验权限都存在
        for (Long pid : request.getPermissionIds()) {
            if (permissionMapper.selectById(pid) == null) {
                throw new BusinessException(ResultCode.PERMISSION_NOT_FOUND);
            }
        }
        rolePermissionMapper.delete(
                new LambdaQueryWrapper<SysRolePermission>()
                        .eq(SysRolePermission::getRoleId, request.getRoleId()));
        for (Long pid : request.getPermissionIds()) {
            SysRolePermission rp = new SysRolePermission();
            rp.setRoleId(request.getRoleId());
            rp.setPermissionId(pid);
            rolePermissionMapper.insert(rp);
        }
    }

    private RoleVO toRoleVO(SysRole role) {
        List<SysRolePermission> rps = rolePermissionMapper.selectList(
                new LambdaQueryWrapper<SysRolePermission>()
                        .eq(SysRolePermission::getRoleId, role.getId()));
        List<Long> permissionIds = rps.stream()
                .map(SysRolePermission::getPermissionId)
                .collect(Collectors.toList());
        return RoleVO.builder()
                .id(role.getId())
                .roleCode(role.getRoleCode())
                .roleName(role.getRoleName())
                .description(role.getDescription())
                .permissionIds(permissionIds)
                .build();
    }
}
