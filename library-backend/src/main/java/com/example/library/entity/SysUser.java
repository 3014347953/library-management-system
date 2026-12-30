package com.example.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统用户
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    /** 密码：BCrypt 哈希存储，禁止返回前端 */
    @JsonIgnore
    private String password;

    private String nickname;

    private String email;

    private String phone;

    /** 状态：1 启用，0 禁用 */
    private Integer status;

    /** Token 版本号：退出登录时 +1，使旧 Token 失效 */
    private Integer tokenVersion;

    @TableLogic
    private Integer deleted;
}
