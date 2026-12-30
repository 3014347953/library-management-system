package com.example.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统权限（接口/操作级别，如 book:create）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
public class SysPermission extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 权限编码，如 book:create / borrow:approve */
    private String permissionCode;

    private String permissionName;

    /** 资源类型：menu / button / api */
    private String resourceType;

    private String description;
}
