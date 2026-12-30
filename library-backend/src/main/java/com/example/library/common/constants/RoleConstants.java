package com.example.library.common.constants;

/**
 * 角色编码常量
 */
public final class RoleConstants {

    private RoleConstants() {
    }

    /** 超级管理员 */
    public static final String SUPER_ADMIN = "SUPER_ADMIN";
    /** 图书管理员 */
    public static final String LIBRARIAN = "LIBRARIAN";
    /** 读者（注册默认角色，最低权限） */
    public static final String READER = "READER";
}
