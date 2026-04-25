package com.library.service.impl;

import com.library.dao.BookRepository;
import com.library.dao.BorrowRepository;
import com.library.dao.CategoryRepository;
import com.library.dao.ReservationRepository;
import com.library.dto.PopularBookDTO;
import com.library.entity.Book;
import com.library.entity.Category;
import com.library.entity.enums.BookStatus;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.service.BookService;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 图书业务实现。
 */
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BorrowRepository borrowRepository;
    private final CategoryRepository categoryRepository;
    private final ReservationRepository reservationRepository;

    @Override
    @Transactional
    public Book create(Long categoryId, String name, String author, String publisher,
                       LocalDate publishDate, Integer initialStock, BookStatus status) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("分类不存在: " + categoryId));
        if (initialStock == null || initialStock < 0) {
            throw new BusinessException("INVALID_STOCK", "初始库存不能为负");
        }
        Book book = Book.builder()
                .name(name)
                .author(author)
                .publisher(publisher)
                .publishDate(publishDate)
                .category(category)
                .stock(initialStock)
                .status(status != null ? status : BookStatus.可借)
                .build();
        return bookRepository.save(book);
    }

    @Override
    @Transactional
    public Book update(Long bookId, Long categoryId, String name, String author, String publisher,
                       LocalDate publishDate, BookStatus status) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("图书不存在: " + bookId));
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("分类不存在: " + categoryId));
        book.setCategory(category);
        book.setName(name);
        book.setAuthor(author);
        book.setPublisher(publisher);
        book.setPublishDate(publishDate);
        if (status != null) {
            book.setStatus(status);
        }
        return bookRepository.save(book);
    }

    @Override
    @Transactional
    public void delete(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new ResourceNotFoundException("图书不存在: " + bookId);
        }
        if (borrowRepository.countByBook_Id(bookId) > 0) {
            throw new BusinessException("BOOK_HAS_BORROWS", "存在借阅记录，无法删除图书");
        }
        if (reservationRepository.countByBook_Id(bookId) > 0) {
            throw new BusinessException("BOOK_HAS_RESERVATIONS", "存在预约记录，无法删除图书");
        }
        bookRepository.deleteById(bookId);
    }

    @Override
    @Transactional(readOnly = true)
    public Book getById(Long bookId) {
        return bookRepository.findDetailById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("图书不存在: " + bookId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> listAll() {
        return bookRepository.findAllWithCategory();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Book> pageBooks(Pageable pageable, Long categoryId, String keyword) {
        if (categoryId != null && StringUtils.hasText(keyword)) {
            return bookRepository.findByCategory_IdAndNameContainingIgnoreCase(categoryId, keyword.trim(), pageable);
        }
        if (categoryId != null) {
            return bookRepository.findByCategory_Id(categoryId, pageable);
        }
        if (StringUtils.hasText(keyword)) {
            return bookRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        }
        return bookRepository.findAllWithCategory(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> findByCategoryId(Long categoryId) {
        return bookRepository.findByCategory_Id(categoryId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> findByNameKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return listAll();
        }
        return bookRepository.findByNameContainingIgnoreCase(keyword.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> findByCategoryAndName(Long categoryId, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findByCategoryId(categoryId);
        }
        return bookRepository.searchByNameAndCategory(keyword.trim(), categoryId);
    }

    @Override
    @Transactional
    public Book updateStock(Long bookId, int newStock) {
        if (newStock < 0) {
            throw new BusinessException("INVALID_STOCK", "库存不能为负");
        }
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("图书不存在: " + bookId));
        book.setStock(newStock);
        return bookRepository.save(book);
    }



    @Override
    @Transactional
    public Book adjustStock(Long bookId, int delta) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("图书不存在"));
        int newStock = book.getStock() + delta;
        if (newStock < 0) {
            throw new BusinessException("STOCK_NEGATIVE", "库存不能为负数");
        }
        book.setStock(newStock);
        // 关键：在事务内提前加载 category，避免懒加载异常
        Hibernate.initialize(book.getCategory());
        return bookRepository.save(book);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PopularBookDTO> getTop10PopularBooks() {
        List<Object[]> rows = borrowRepository.countBorrowsGroupByBook(PageRequest.of(0, 10));
        List<PopularBookDTO> result = new ArrayList<>();
        for (Object[] row : rows) {
            Long bookId = (Long) row[0];
            Number cnt = (Number) row[1];
            bookRepository.findById(bookId).ifPresent(book -> result.add(PopularBookDTO.builder()
                    .bookId(bookId)
                    .bookName(book.getName())
                    .author(book.getAuthor())
                    .borrowCount(cnt.longValue())
                    .build()));
        }
        return result;
    }
}
