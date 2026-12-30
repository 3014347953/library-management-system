package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.common.exception.BusinessException;
import com.example.library.common.result.PageResult;
import com.example.library.common.result.ResultCode;
import com.example.library.dto.BookQueryRequest;
import com.example.library.dto.BookRequest;
import com.example.library.entity.Book;
import com.example.library.entity.BookCategory;
import com.example.library.mapper.BookCategoryMapper;
import com.example.library.mapper.BookMapper;
import com.example.library.vo.BookVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 图书服务（含分页 + 关键词搜索）
 */
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookMapper bookMapper;
    private final BookCategoryMapper categoryMapper;

    /**
     * 分页查询：支持关键词（书名/作者/ISBN）、分类、状态筛选
     */
    public PageResult<BookVO> page(BookQueryRequest query) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String kw = query.getKeyword();
            wrapper.and(w -> w.like(Book::getTitle, kw)
                    .or().like(Book::getAuthor, kw)
                    .or().like(Book::getIsbn, kw));
        }
        if (query.getCategoryId() != null) {
            wrapper.eq(Book::getCategoryId, query.getCategoryId());
        }
        if (query.getStatus() != null) {
            wrapper.eq(Book::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(Book::getId);
        Page<Book> page = bookMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);

        List<BookVO> records = toVOList(page.getRecords());
        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    public BookVO getById(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        return toVOList(Collections.singletonList(book)).get(0);
    }

    @Transactional(rollbackFor = Exception.class)
    public void create(BookRequest request) {
        if (categoryMapper.selectById(request.getCategoryId()) == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        Book book = new Book();
        book.setIsbn(request.getIsbn());
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPublisher(request.getPublisher());
        book.setCategoryId(request.getCategoryId());
        book.setTotalStock(request.getTotalStock());
        book.setAvailableStock(request.getTotalStock()); // 新增时可借数量 = 馆藏总数
        book.setPrice(request.getPrice());
        book.setDescription(request.getDescription());
        book.setCoverUrl(request.getCoverUrl());
        book.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        book.setDeleted(0);
        bookMapper.insert(book);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, BookRequest request) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        if (request.getCategoryId() != null
                && categoryMapper.selectById(request.getCategoryId()) == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        if (request.getIsbn() != null) {
            book.setIsbn(request.getIsbn());
        }
        if (request.getTitle() != null) {
            book.setTitle(request.getTitle());
        }
        if (request.getAuthor() != null) {
            book.setAuthor(request.getAuthor());
        }
        if (request.getPublisher() != null) {
            book.setPublisher(request.getPublisher());
        }
        if (request.getCategoryId() != null) {
            book.setCategoryId(request.getCategoryId());
        }
        if (request.getPrice() != null) {
            book.setPrice(request.getPrice());
        }
        if (request.getDescription() != null) {
            book.setDescription(request.getDescription());
        }
        if (request.getCoverUrl() != null) {
            book.setCoverUrl(request.getCoverUrl());
        }
        if (request.getStatus() != null) {
            book.setStatus(request.getStatus());
        }
        // 馆藏数量变化时同步调整可借数量
        if (request.getTotalStock() != null && !request.getTotalStock().equals(book.getTotalStock())) {
            int oldTotal = book.getTotalStock() == null ? 0 : book.getTotalStock();
            int delta = request.getTotalStock() - oldTotal;
            int newAvailable = (book.getAvailableStock() == null ? 0 : book.getAvailableStock()) + delta;
            if (newAvailable < 0) {
                throw new BusinessException("馆藏数量不能小于已借出数量");
            }
            book.setAvailableStock(newAvailable);
            book.setTotalStock(request.getTotalStock());
        }
        bookMapper.updateById(book);
    }

    public void delete(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        bookMapper.deleteById(id); // 逻辑删除
    }

    private List<BookVO> toVOList(List<Book> books) {
        if (books.isEmpty()) {
            return Collections.emptyList();
        }
        // 批量加载分类名称
        Set<Long> categoryIds = books.stream()
                .map(Book::getCategoryId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> categoryNameMap = Collections.emptyMap();
        if (!categoryIds.isEmpty()) {
            List<BookCategory> categories = categoryMapper.selectBatchIds(categoryIds);
            categoryNameMap = categories.stream()
                    .collect(Collectors.toMap(BookCategory::getId, BookCategory::getName, (a, b) -> a));
        }
        Map<Long, String> finalMap = categoryNameMap;
        return books.stream().map(b -> BookVO.builder()
                .id(b.getId())
                .isbn(b.getIsbn())
                .title(b.getTitle())
                .author(b.getAuthor())
                .publisher(b.getPublisher())
                .categoryId(b.getCategoryId())
                .categoryName(finalMap.getOrDefault(b.getCategoryId(), null))
                .totalStock(b.getTotalStock())
                .availableStock(b.getAvailableStock())
                .price(b.getPrice())
                .description(b.getDescription())
                .coverUrl(b.getCoverUrl())
                .status(b.getStatus())
                .createdAt(b.getCreatedAt())
                .build()).collect(Collectors.toList());
    }
}
