package com.example.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@Schema(description = "用户列表项")
public class UserVO {

    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private Integer status;
    private Integer tokenVersion;

    @Schema(description = "角色名称列表")
    private List<String> roleNames;

    @Schema(description = "角色 id 列表")
    private List<Long> roleIds;

    private LocalDateTime createdAt;
}
