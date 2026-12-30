package com.example.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "借阅记录分页查询条件")
public class BorrowQueryRequest extends PageRequest {

    @Schema(description = "借阅人 id（管理员可按用户筛选）")
    private Long userId;

    @Schema(description = "状态（PENDING/BORROWED/RETURNED/REJECTED/OVERDUE/CANCELED）")
    private String status;

    @Schema(description = "关键词（书名/用户名模糊匹配，需连表；这里按用户名或书名 id 简化）")
    private String keyword;
}
