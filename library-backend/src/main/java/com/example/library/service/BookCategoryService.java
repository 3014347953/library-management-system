package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.common.exception.BusinessException;
import com.example.library.common.result.ResultCode;
import com.example.library.dto.CategoryRequest;
import com.example.library.entity.Book;
import com.example.library.entity.BookCategory;
import com.example.library.mapper.BookCategoryMapper;
import com.example.library.mapper.BookMapper;
import com.example.library.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 图书分类服务
 */
@Service
@RequiredArgsConstructor
public class BookCategoryService {

    private final BookCategoryMapper categoryMapper;
    private final BookMapper bookMapper;

    public List<CategoryVO> list() {
        List<BookCategory> list = categoryMapper.selectList(
                new LambdaQueryWrapper<BookCategory>().orderByAsc(BookCategory::getId));
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    public CategoryVO getById(Long id) {
        BookCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        return toVO(category);
    }

    public void create(CategoryRequest request) {
        Long count = categoryMapper.selectCount(
                new LambdaQueryWrapper<BookCategory>().eq(BookCategory::getName, request.getName()));
        if (count != null && count > 0) {
            throw new BusinessException("分类名称已存在");
        }
        BookCategory category = new BookCategory();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        categoryMapper.insert(category);
    }

    public void update(Long id, CategoryRequest request) {
        BookCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        if (request.getName() != null) {
            category.setName(request.getName());
        }
        category.setDescription(request.getDescription());
        categoryMapper.updateById(category);
    }

    public void delete(Long id) {
        BookCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        Long bookCount = bookMapper.selectCount(
                new LambdaQueryWrapper<Book>().eq(Book::getCategoryId, id));
        if (bookCount != null && bookCount > 0) {
            throw new BusinessException(ResultCode.CATEGORY_HAS_BOOKS);
        }
        categoryMapper.deleteById(id);
    }

    private CategoryVO toVO(BookCategory c) {
        return CategoryVO.builder()
                .id(c.getId())
                .name(c.getName())
                .description(c.getDescription())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
