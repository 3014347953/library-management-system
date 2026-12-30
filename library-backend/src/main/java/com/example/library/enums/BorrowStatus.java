package com.example.library.enums;

import lombok.Getter;

/**
 * 借阅记录状态
 * 状态流转（后端校验非法跳转）：
 *   PENDING（待借出） --读者提交-->
 *   BORROWED（已借出） --管理员批准借出--> 或 REJECTED（已驳回） --管理员驳回-->
 *   RETURNED（已归还） --管理员确认归还-->
 *   OVERDUE（已逾期） --系统标记-->（可由 BORROWED 转入）
 *   CANCELED（已取消） --读者取消待借出-->
 */
@Getter
public enum BorrowStatus {

    PENDING("PENDING", "待借出"),
    BORROWED("BORROWED", "已借出"),
    RETURNED("RETURNED", "已归还"),
    REJECTED("REJECTED", "已驳回"),
    OVERDUE("OVERDUE", "已逾期"),
    CANCELED("CANCELED", "已取消");

    private final String code;
    private final String desc;

    BorrowStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static BorrowStatus fromCode(String code) {
        for (BorrowStatus s : values()) {
            if (s.code.equals(code)) {
                return s;
            }
        }
        return null;
    }
}
