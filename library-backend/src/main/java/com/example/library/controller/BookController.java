package com.example.library.controller;

import com.example.library.common.result.PageResult;
import com.example.library.common.result.Result;
import com.example.library.dto.BookQueryRequest;
import com.example.library.dto.BookRequest;
import com.example.library.service.BookService;
import com.example.library.vo.BookVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 图书控制器：分页搜索 + 增删改查
 */
@Tag(name = "图书管理")
@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @Operation(summary = "分页查询图书（支持关键词/分类/状态筛选）")
    @GetMapping
    @PreAuthorize("hasAuthority('book:list')")
    public Result<PageResult<BookVO>> page(BookQueryRequest query) {
        return Result.success(bookService.page(query));
    }

    @Operation(summary = "查询图书详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('book:view')")
    public Result<BookVO> getById(@PathVariable Long id) {
        return Result.success(bookService.getById(id));
    }

    @Operation(summary = "新增图书")
    @PostMapping
    @PreAuthorize("hasAuthority('book:create')")
    public Result<Void> create(@Valid @RequestBody BookRequest request) {
        bookService.create(request);
        return Result.success();
    }

    @Operation(summary = "更新图书")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('book:update')")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        bookService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "删除图书")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('book:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return Result.success();
    }
}
