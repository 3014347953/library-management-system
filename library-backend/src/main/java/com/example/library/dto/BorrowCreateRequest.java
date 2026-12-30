package com.example.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "提交借阅请求")
public class BorrowCreateRequest {

    @NotNull(message = "图书 id 不能为空")
    @Schema(description = "图书 id", example = "1")
    private Long bookId;

    @Schema(description = "备注")
    private String remark;
}
