package com.example.library.common.result;

import lombok.Getter;

/**
 * 业务状态码枚举
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),

    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),

    BUSINESS_ERROR(1000, "业务异常"),

    // 认证相关
    USERNAME_OR_PASSWORD_ERROR(1001, "用户名或密码错误"),
    USERNAME_ALREADY_EXISTS(1002, "用户名已存在"),
    ACCOUNT_DISABLED(1003, "账号已被禁用"),
    TOKEN_INVALID(1004, "Token 无效或已过期"),
    OLD_PASSWORD_ERROR(1005, "原密码错误"),

    // 业务相关
    BOOK_NOT_FOUND(2001, "图书不存在"),
    BOOK_OUT_OF_STOCK(2002, "图书库存不足"),
    BORROW_NOT_FOUND(2003, "借阅记录不存在"),
    ILLEGAL_STATUS_TRANSITION(2004, "非法的状态流转"),
    NOT_OWNER_OF_DATA(2005, "无权操作他人数据"),
    DUPLICATE_BORROW(2006, "您已借阅该书且尚未归还"),
    CATEGORY_NOT_FOUND(2007, "分类不存在"),
    CATEGORY_HAS_BOOKS(2008, "该分类下仍有图书，无法删除"),

    USER_NOT_FOUND(3001, "用户不存在"),
    ROLE_NOT_FOUND(3002, "角色不存在"),
    PERMISSION_NOT_FOUND(3003, "权限不存在"),
    CANNOT_DELETE_SELF(3004, "不能删除自己"),
    ;

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
