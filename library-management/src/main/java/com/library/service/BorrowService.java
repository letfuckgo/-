package com.library.service;

import com.library.entity.Borrow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 借阅：借书、还书、读者借阅列表（支持分页）。
 */
public interface BorrowService {

    int DEFAULT_BORROW_DAYS = 30;

    Borrow borrowBook(Long readerId, Long bookId, int borrowDays);

    Borrow returnBook(Long readerId, Long borrowId);

    List<Borrow> listByReader(Long readerId);

    Page<Borrow> pageByReader(Long readerId, Pageable pageable);
    // BorrowService.java
    // BorrowService.java
    Page<Borrow> findAll(Pageable pageable);
    Page<Borrow> findByStatus(String status, Pageable pageable);
}
