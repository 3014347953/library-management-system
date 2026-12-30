package com.example.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 借阅记录（业务实体）
 * 一个用户(user)可有多条借阅记录；一本图书(book)可有多条借阅记录 → 一对多
 * 状态流转由后端控制，不同角色负责不同步骤。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("borrow_record")
public class BorrowRecord extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 借阅人 id */
    private Long userId;

    /** 图书 id */
    private Long bookId;

    /** 借阅日期（申请日期） */
    private LocalDate borrowDate;

    /** 应还日期 */
    private LocalDate dueDate;

    /** 实际归还日期 */
    private LocalDate returnDate;

    /** 状态：PENDING / BORROWED / RETURNED / REJECTED / OVERDUE / CANCELED */
    private String status;

    private String remark;
}
