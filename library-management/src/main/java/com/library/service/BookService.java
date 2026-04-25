package com.library.service;

import com.library.dto.PopularBookDTO;
import com.library.entity.Book;
import com.library.entity.enums.BookStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/**
 * 图书：增删改查、按分类/名称检索、库存维护、分页、热门统计。
 */
public interface BookService {

    Book create(Long categoryId, String name, String author, String publisher,
                LocalDate publishDate, Integer initialStock, BookStatus status);

    Book update(Long bookId, Long categoryId, String name, String author, String publisher,
                LocalDate publishDate, BookStatus status);

    void delete(Long bookId);

    Book getById(Long bookId);

    List<Book> listAll();

    /** 分页：分类、书名关键字均可选；都空则全部分页 */
    Page<Book> pageBooks(Pageable pageable, Long categoryId, String keyword);

    List<Book> findByCategoryId(Long categoryId);

    List<Book> findByNameKeyword(String keyword);

    List<Book> findByCategoryAndName(Long categoryId, String keyword);

    Book updateStock(Long bookId, int newStock);

    Book adjustStock(Long bookId, int delta);

    /** 借阅次数 TOP10 */
    List<PopularBookDTO> getTop10PopularBooks();
}
