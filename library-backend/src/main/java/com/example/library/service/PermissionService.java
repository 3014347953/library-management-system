package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.entity.SysPermission;
import com.example.library.mapper.SysPermissionMapper;
import com.example.library.vo.PermissionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限服务
 */
@Service
@RequiredArgsConstructor
public class PermissionService {

    private final SysPermissionMapper permissionMapper;

    /**
     * 查询全部权限（供角色分配时选择）
     */
    public List<PermissionVO> list() {
        List<SysPermission> permissions = permissionMapper.selectList(
                new LambdaQueryWrapper<SysPermission>().orderByAsc(SysPermission::getId));
        return permissions.stream()
                .map(p -> PermissionVO.builder()
                        .id(p.getId())
                        .permissionCode(p.getPermissionCode())
                        .permissionName(p.getPermissionName())
                        .resourceType(p.getResourceType())
                        .description(p.getDescription())
                        .build())
                .collect(Collectors.toList());
    }
}
