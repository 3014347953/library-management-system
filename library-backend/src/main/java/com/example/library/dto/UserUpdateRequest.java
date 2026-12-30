package com.example.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
@Schema(description = "更新用户请求")
public class UserUpdateRequest {

    private String nickname;

    @Email(message = "邮箱格式不正确")
    private String email;

    private String phone;

    @Schema(description = "状态：1 启用，0 禁用")
    private Integer status;
}
