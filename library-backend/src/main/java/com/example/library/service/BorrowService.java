package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.common.exception.BusinessException;
import com.example.library.common.result.PageResult;
import com.example.library.common.result.ResultCode;
import com.example.library.dto.BorrowCreateRequest;
import com.example.library.dto.BorrowQueryRequest;
import com.example.library.entity.Book;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.SysUser;
import com.example.library.enums.BorrowStatus;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.mapper.SysUserMapper;
import com.example.library.security.SecurityUtils;
import com.example.library.vo.BorrowVO;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 借阅服务：跨角色状态流转 + 数据归属校验（防水平越权）
 *
 * 状态机：
 *   PENDING（待借出）  --读者提交-->
 *     ├─ BORROWED（已借出） --管理员批准-->
 *     │     ├─ RETURNED（已归还） --管理员确认归还-->
 *     │     └─ OVERDUE（已逾期） --逾期标记-->（仍可归还）
 *     ├─ REJECTED（已驳回） --管理员驳回-->
 *     └─ CANCELED（已取消） --读者取消（仅本人）-->
 *   非法跳转后端拒绝。
 */
@Service
@RequiredArgsConstructor
public class BorrowService {

    private final BorrowRecordMapper borrowMapper;
    private final BookMapper bookMapper;
    private final SysUserMapper userMapper;

    private static final int BORROW_DAYS = 30;
    /** 可查看全部借阅记录的权限（管理员/图书管理员） */
    private static final String PERM_LIST_ALL = "borrow:listAll";

    /**
     * 读者提交借阅申请 → PENDING
     */
    @Transactional(rollbackFor = Exception.class)
    public Long submit(BorrowCreateRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Book book = bookMapper.selectById(request.getBookId());
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        if (book.getAvailableStock() == null || book.getAvailableStock() <= 0) {
            throw new BusinessException(ResultCode.BOOK_OUT_OF_STOCK);
        }
        // 同一用户同一本书存在未结束记录则不允许重复借阅
        Long active = borrowMapper.selectCount(
                new LambdaQueryWrapper<BorrowRecord>()
                        .eq(BorrowRecord::getUserId, userId)
                        .eq(BorrowRecord::getBookId, request.getBookId())
                        .in(BorrowRecord::getStatus,
                                BorrowStatus.PENDING.getCode(),
                                BorrowStatus.BORROWED.getCode(),
                                BorrowStatus.OVERDUE.getCode()));
        if (active != null && active > 0) {
            throw new BusinessException(ResultCode.DUPLICATE_BORROW);
        }

        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(book.getId());
        record.setBorrowDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(BORROW_DAYS));
        record.setStatus(BorrowStatus.PENDING.getCode());
        record.setRemark(request.getRemark());
        borrowMapper.insert(record);
        return record.getId();
    }

    /**
     * 管理员批准借出：PENDING → BORROWED，扣减可借库存
     */
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id) {
        BorrowRecord record = loadRecord(id);
        ensureStatus(record, BorrowStatus.PENDING.getCode());
        Book book = bookMapper.selectById(record.getBookId());
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        if (book.getAvailableStock() == null || book.getAvailableStock() <= 0) {
            throw new BusinessException(ResultCode.BOOK_OUT_OF_STOCK);
        }
        book.setAvailableStock(book.getAvailableStock() - 1);
        bookMapper.updateById(book);

        record.setStatus(BorrowStatus.BORROWED.getCode());
        borrowMapper.updateById(record);
    }

    /**
     * 管理员驳回：PENDING → REJECTED
     */
    public void reject(Long id) {
        BorrowRecord record = loadRecord(id);
        ensureStatus(record, BorrowStatus.PENDING.getCode());
        record.setStatus(BorrowStatus.REJECTED.getCode());
        borrowMapper.updateById(record);
    }

    /**
     * 管理员确认归还：BORROWED / OVERDUE → RETURNED，恢复可借库存
     */
    @Transactional(rollbackFor = Exception.class)
    public void returnBook(Long id) {
        BorrowRecord record = loadRecord(id);
        String status = record.getStatus();
        if (!BorrowStatus.BORROWED.getCode().equals(status)
                && !BorrowStatus.OVERDUE.getCode().equals(status)) {
            throw new BusinessException(ResultCode.ILLEGAL_STATUS_TRANSITION);
        }
        Book book = bookMapper.selectById(record.getBookId());
        if (book != null) {
            int available = book.getAvailableStock() == null ? 0 : book.getAvailableStock();
            book.setAvailableStock(available + 1);
            bookMapper.updateById(book);
        }
        record.setStatus(BorrowStatus.RETURNED.getCode());
        record.setReturnDate(LocalDate.now());
        borrowMapper.updateById(record);
    }

    /**
     * 读者取消自己的待借出申请：PENDING → CANCELED（仅本人，防水平越权）
     */
    public void cancel(Long id) {
        BorrowRecord record = loadRecord(id);
        checkOwner(record);
        ensureStatus(record, BorrowStatus.PENDING.getCode());
        record.setStatus(BorrowStatus.CANCELED.getCode());
        borrowMapper.updateById(record);
    }

    /**
     * 标记逾期：BORROWED 且 dueDate < 今天 → OVERDUE
     * 由定时任务每日凌晨执行，也提供手动接口供演示。
     */
    @Transactional(rollbackFor = Exception.class)
    public int markOverdue() {
        List<BorrowRecord> list = borrowMapper.selectList(
                new LambdaQueryWrapper<BorrowRecord>()
                        .eq(BorrowRecord::getStatus, BorrowStatus.BORROWED.getCode())
                        .lt(BorrowRecord::getDueDate, LocalDate.now()));
        for (BorrowRecord record : list) {
            record.setStatus(BorrowStatus.OVERDUE.getCode());
            borrowMapper.updateById(record);
        }
        return list.size();
    }

    /** 定时任务：每天 02:00 标记逾期 */
    @Scheduled(cron = "0 0 2 * * ?")
    public void scheduledMarkOverdue() {
        int n = markOverdue();
        if (n > 0) {
            // 仅记录日志，不影响业务
        }
    }

    /**
     * 分页查询：支持按用户、状态、关键词（用户名/书名）筛选；
     * 无 borrow:listAll 权限的用户只能看到自己的记录（防水平越权）。
     */
    public PageResult<BorrowVO> page(BorrowQueryRequest query) {
        boolean canViewAll = SecurityUtils.hasPermission(PERM_LIST_ALL);
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();

        if (!canViewAll) {
            // 普通读者强制只查自己
            wrapper.eq(BorrowRecord::getUserId, SecurityUtils.getCurrentUserId());
        } else if (query.getUserId() != null) {
            wrapper.eq(BorrowRecord::getUserId, query.getUserId());
        }

        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(BorrowRecord::getStatus, query.getStatus());
        }

        if (StringUtils.hasText(query.getKeyword())) {
            String kw = query.getKeyword();
            List<Long> userIds = userMapper.selectList(
                            new LambdaQueryWrapper<SysUser>().like(SysUser::getUsername, kw))
                    .stream().map(SysUser::getId).collect(Collectors.toList());
            List<Long> bookIds = bookMapper.selectList(
                            new LambdaQueryWrapper<Book>().like(Book::getTitle, kw))
                    .stream().map(Book::getId).collect(Collectors.toList());
            wrapper.and(w -> {
                boolean hasU = !userIds.isEmpty();
                boolean hasB = !bookIds.isEmpty();
                if (hasU) {
                    w.in(BorrowRecord::getUserId, userIds);
                }
                if (hasU && hasB) {
                    w.or();
                }
                if (hasB) {
                    w.in(BorrowRecord::getBookId, bookIds);
                }
                if (!hasU && !hasB) {
                    w.eq(BorrowRecord::getId, -1L); // 无匹配，保证返回空
                }
            });
        }
        wrapper.orderByDesc(BorrowRecord::getId);

        Page<BorrowRecord> page = borrowMapper.selectPage(
                new Page<>(query.getPage(), query.getSize()), wrapper);
        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(),
                toVOList(page.getRecords()));
    }

    /**
     * 查询详情：无全部权限者只能查看自己的记录
     */
    public BorrowVO getById(Long id) {
        BorrowRecord record = loadRecord(id);
        if (!SecurityUtils.hasPermission(PERM_LIST_ALL)) {
            checkOwner(record);
        }
        return toVOList(Collections.singletonList(record)).get(0);
    }

    // ---------- 私有方法 ----------

    private BorrowRecord loadRecord(Long id) {
        BorrowRecord record = borrowMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(ResultCode.BORROW_NOT_FOUND);
        }
        return record;
    }

    private void ensureStatus(BorrowRecord record, String expected) {
        if (!expected.equals(record.getStatus())) {
            throw new BusinessException(ResultCode.ILLEGAL_STATUS_TRANSITION);
        }
    }

    /** 数据归属校验：只能操作自己的数据，否则抛 403 */
    private void checkOwner(BorrowRecord record) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null || !currentUserId.equals(record.getUserId())) {
            throw new AccessDeniedException(ResultCode.NOT_OWNER_OF_DATA.getMessage());
        }
    }

    private List<BorrowVO> toVOList(List<BorrowRecord> records) {
        if (records.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> userIds = records.stream()
                .map(BorrowRecord::getUserId).collect(Collectors.toSet());
        Set<Long> bookIds = records.stream()
                .map(BorrowRecord::getBookId).collect(Collectors.toSet());

        Map<Long, String> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, SysUser::getUsername, (a, b) -> a));
        Map<Long, String> bookMap = bookIds.isEmpty() ? Collections.emptyMap()
                : bookMapper.selectBatchIds(bookIds).stream()
                .collect(Collectors.toMap(Book::getId, Book::getTitle, (a, b) -> a));

        return records.stream().map(r -> {
            BorrowStatus bs = BorrowStatus.fromCode(r.getStatus());
            return BorrowVO.builder()
                    .id(r.getId())
                    .userId(r.getUserId())
                    .username(userMap.get(r.getUserId()))
                    .bookId(r.getBookId())
                    .bookTitle(bookMap.get(r.getBookId()))
                    .borrowDate(r.getBorrowDate())
                    .dueDate(r.getDueDate())
                    .returnDate(r.getReturnDate())
                    .status(r.getStatus())
                    .statusDesc(bs == null ? r.getStatus() : bs.getDesc())
                    .remark(r.getRemark())
                    .createdAt(r.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }
}
