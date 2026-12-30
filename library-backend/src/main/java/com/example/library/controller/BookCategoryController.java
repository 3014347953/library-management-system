package com.example.library.controller;

import com.example.library.common.result.Result;
import com.example.library.dto.CategoryRequest;
import com.example.library.service.BookCategoryService;
import com.example.library.vo.CategoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 图书分类控制器
 */
@Tag(name = "图书分类管理")
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class BookCategoryController {

    private final BookCategoryService categoryService;

    @Operation(summary = "查询全部分类")
    @GetMapping
    @PreAuthorize("hasAuthority('category:list')")
    public Result<List<CategoryVO>> list() {
        return Result.success(categoryService.list());
    }

    @Operation(summary = "查询分类详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('category:list')")
    public Result<CategoryVO> getById(@PathVariable Long id) {
        return Result.success(categoryService.getById(id));
    }

    @Operation(summary = "新增分类")
    @PostMapping
    @PreAuthorize("hasAuthority('category:create')")
    public Result<Void> create(@Valid @RequestBody CategoryRequest request) {
        categoryService.create(request);
        return Result.success();
    }

    @Operation(summary = "更新分类")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('category:update')")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        categoryService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('category:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }
}
