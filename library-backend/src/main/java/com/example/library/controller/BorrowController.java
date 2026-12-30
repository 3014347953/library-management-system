package com.example.library.controller;

import com.example.library.common.result.PageResult;
import com.example.library.common.result.Result;
import com.example.library.dto.BorrowCreateRequest;
import com.example.library.dto.BorrowQueryRequest;
import com.example.library.service.BorrowService;
import com.example.library.vo.BorrowVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 借阅控制器：跨角色状态流转，每个操作在后端强制校验权限与归属
 */
@Tag(name = "借阅管理")
@RestController
@RequestMapping("/borrows")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    @Operation(summary = "读者提交借阅申请（→ 待借出）")
    @PostMapping
    @PreAuthorize("hasAuthority('borrow:create')")
    public Result<Long> submit(@Valid @RequestBody BorrowCreateRequest request) {
        return Result.success(borrowService.submit(request));
    }

    @Operation(summary = "分页查询借阅记录（读者仅能看到自己的）")
    @GetMapping
    @PreAuthorize("hasAuthority('borrow:list') or hasAuthority('borrow:listAll')")
    public Result<PageResult<BorrowVO>> page(BorrowQueryRequest query) {
        return Result.success(borrowService.page(query));
    }

    @Operation(summary = "查询借阅详情（读者仅能查看自己的）")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('borrow:view') or hasAuthority('borrow:listAll')")
    public Result<BorrowVO> getById(@PathVariable Long id) {
        return Result.success(borrowService.getById(id));
    }

    @Operation(summary = "管理员批准借出（待借出 → 已借出）")
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('borrow:approve')")
    public Result<Void> approve(@PathVariable Long id) {
        borrowService.approve(id);
        return Result.success();
    }

    @Operation(summary = "管理员驳回（待借出 → 已驳回）")
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAuthority('borrow:reject')")
    public Result<Void> reject(@PathVariable Long id) {
        borrowService.reject(id);
        return Result.success();
    }

    @Operation(summary = "管理员确认归还（已借出/已逾期 → 已归还）")
    @PutMapping("/{id}/return")
    @PreAuthorize("hasAuthority('borrow:return')")
    public Result<Void> returnBook(@PathVariable Long id) {
        borrowService.returnBook(id);
        return Result.success();
    }

    @Operation(summary = "读者取消自己的待借出申请（→ 已取消）")
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('borrow:cancel')")
    public Result<Void> cancel(@PathVariable Long id) {
        borrowService.cancel(id);
        return Result.success();
    }

    @Operation(summary = "手动标记逾期（已借出且超期 → 已逾期）")
    @PutMapping("/mark-overdue")
    @PreAuthorize("hasAuthority('borrow:return')")
    public Result<Integer> markOverdue() {
        return Result.success(borrowService.markOverdue());
    }
}
