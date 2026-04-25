package com.library.service.impl;

import com.library.dao.BookRepository;
import com.library.dao.BorrowRepository;
import com.library.dao.FineRepository;
import com.library.dao.ReaderRepository;
import com.library.entity.Book;
import com.library.entity.Borrow;
import com.library.entity.Fine;
import com.library.entity.Reader;
import com.library.entity.enums.BookStatus;
import com.library.entity.enums.BorrowStatus;
import com.library.entity.enums.PayStatus;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.service.BorrowService;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 借阅业务实现（库存与罚款均在应用层处理）。
 */
@Service
@RequiredArgsConstructor
public class BorrowServiceImpl implements BorrowService {

    private final BorrowRepository borrowRepository;
    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final FineRepository fineRepository;

    @Override
    @Transactional
    public Borrow borrowBook(Long readerId, Long bookId, int borrowDays) {
        int days = borrowDays > 0 ? borrowDays : DEFAULT_BORROW_DAYS;
        Reader reader = readerRepository.findById(readerId)
                .orElseThrow(() -> new ResourceNotFoundException("读者不存在: " + readerId));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("图书不存在: " + bookId));
        if (book.getStatus() != BookStatus.可借) {
            throw new BusinessException("BOOK_NOT_AVAILABLE", "图书不可借（已下架或非可借状态）");
        }
        if (book.getStock() == null || book.getStock() < 1) {
            throw new BusinessException("INSUFFICIENT_STOCK", "库存不足，无法借阅");
        }
        LocalDateTime now = LocalDateTime.now();
        Borrow borrow = Borrow.builder()
                .reader(reader)
                .book(book)
                .borrowTime(now)
                .returnTime(now.plusDays(days))
                .status(BorrowStatus.未还)
                .build();
        book.setStock(book.getStock() - 1);
        bookRepository.save(book);
        Borrow saved = borrowRepository.save(borrow);
        return borrowRepository.findBorrowDetailById(saved.getId()).orElse(saved);
    }

    @Override
    @Transactional
    public Borrow returnBook(Long readerId, Long borrowId) {
        Borrow borrow = borrowRepository.findBorrowDetailById(borrowId)
                .orElseThrow(() -> new ResourceNotFoundException("借阅记录不存在: " + borrowId));
        if (!borrow.getReader().getId().equals(readerId)) {
            throw new BusinessException("FORBIDDEN", "无权归还该借阅记录");
        }
        if (borrow.getStatus() == BorrowStatus.已还) {
            throw new BusinessException("ALREADY_RETURNED", "图书已归还");
        }
        Book book = bookRepository.findById(borrow.getBook().getId())
                .orElseThrow(() -> new ResourceNotFoundException("图书不存在"));
        LocalDateTime deadline = borrow.getReturnTime();
        LocalDateTime now = LocalDateTime.now();
        borrow.setActualReturnTime(now);
        borrow.setStatus(BorrowStatus.已还);
        book.setStock(book.getStock() + 1);
        bookRepository.save(book);
        borrowRepository.save(borrow);

        if (now.isAfter(deadline)) {
            long overdueDays = ChronoUnit.DAYS.between(deadline.toLocalDate(), now.toLocalDate());
            if (overdueDays > 0 && fineRepository.findByBorrow_Id(borrow.getId()).isEmpty()) {
                Fine fine = Fine.builder()
                        .borrow(borrow)
                        .fineAmount(BigDecimal.valueOf(overdueDays))
                        .fineTime(now)
                        .payStatus(PayStatus.未支付)
                        .build();
                fineRepository.save(fine);
            }
        }
        return borrowRepository.findBorrowDetailById(borrowId).orElse(borrow);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Borrow> listByReader(Long readerId) {
        if (!readerRepository.existsById(readerId)) {
            throw new ResourceNotFoundException("读者不存在: " + readerId);
        }
        return borrowRepository.findByReader_IdOrderByBorrowTimeDesc(readerId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Borrow> pageByReader(Long readerId, Pageable pageable) {
        if (!readerRepository.existsById(readerId)) {
            throw new ResourceNotFoundException("读者不存在: " + readerId);
        }
        return borrowRepository.findByReader_IdOrderByBorrowTimeDesc(readerId, pageable);
    }
    @Override
    @Transactional(readOnly = true)
    public Page<Borrow> findAll(Pageable pageable) {
        Page<Borrow> page = borrowRepository.findAll(pageable);
        // 避免懒加载异常
        page.forEach(borrow -> {
            Hibernate.initialize(borrow.getBook());
            Hibernate.initialize(borrow.getReader());
        });
        return page;
    }
    @Override
    @Transactional(readOnly = true)
    public Page<Borrow> findByStatus(String status, Pageable pageable) {
        BorrowStatus borrowStatus = BorrowStatus.fromValue(status);
        Page<Borrow> page = borrowRepository.findByStatus(borrowStatus, pageable);
        // 手动加载关联对象，避免懒加载异常
        page.forEach(borrow -> {
            Hibernate.initialize(borrow.getBook());
            Hibernate.initialize(borrow.getReader());
        });
        return page;
    }
}
