package com.library.controller;

import com.library.converter.BookConverter;
import com.library.dto.BookDTO;
import com.library.dto.PopularBookDTO;
import com.library.dto.request.BookCreateRequest;
import com.library.dto.request.BookUpdateRequest;
import com.library.dto.request.StockAdjustRequest;
import com.library.dto.request.StockUpdateRequest;
import com.library.dto.response.ApiResponse;
import com.library.dto.response.PageResult;
import com.library.entity.Book;
import com.library.entity.enums.BookStatus;
import com.library.exception.BusinessException;
import com.library.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 图书 API：分页列表、热门 TOP10、增删改与库存（管理员）。
 */
@RestController
@RequestMapping("/api/books")
@Validated
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final BookConverter bookConverter;

    /**
     * 分页列表：支持 categoryId、keyword（书名模糊）筛选；默认按 id 降序。
     */
    @GetMapping
    public ApiResponse<PageResult<BookDTO>> page(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return ApiResponse.ok(PageResult.map(
                bookService.pageBooks(pageable, categoryId, StringUtils.hasText(keyword) ? keyword : null),
                bookConverter::toDTO));
    }

    /** 借阅次数 TOP10 */
    @GetMapping("/popular/top10")
    public ApiResponse<List<PopularBookDTO>> top10Popular() {
        return ApiResponse.ok(bookService.getTop10PopularBooks());
    }

    @GetMapping("/{id}")
    public ApiResponse<BookDTO> get(@PathVariable Long id) {
        return ApiResponse.ok(bookConverter.toDTO(bookService.getById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('LIBRARIAN','SUPER_ADMIN','ADMIN')")
    public ApiResponse<BookDTO> create(@Valid @RequestBody BookCreateRequest req) {
        Book book = bookService.create(
                req.getCategoryId(),
                req.getName(),
                req.getAuthor(),
                req.getPublisher(),
                req.getPublishDate(),
                req.getInitialStock(),
                parseBookStatus(req.getStatus())
        );
        return ApiResponse.ok(bookConverter.toDTO(bookService.getById(book.getId())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('LIBRARIAN','SUPER_ADMIN','ADMIN')")
    public ApiResponse<BookDTO> update(@PathVariable Long id, @Valid @RequestBody BookUpdateRequest req) {
        BookStatus st = null;
        if (StringUtils.hasText(req.getStatus())) {
            st = parseBookStatus(req.getStatus());
        }
        bookService.update(id, req.getCategoryId(), req.getName(), req.getAuthor(),
                req.getPublisher(), req.getPublishDate(), st);
        return ApiResponse.ok(bookConverter.toDTO(bookService.getById(id)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('LIBRARIAN','SUPER_ADMIN','ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return ApiResponse.ok("已删除", null);
    }

    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasAnyRole('LIBRARIAN','SUPER_ADMIN','ADMIN')")
    public ApiResponse<BookDTO> updateStock(@PathVariable Long id, @Valid @RequestBody StockUpdateRequest req) {
        Book book = bookService.updateStock(id, req.getNewStock());
        return ApiResponse.ok(bookConverter.toDTO(book));
    }

    @PatchMapping("/{id}/stock/adjust")
    @PreAuthorize("hasAnyRole('LIBRARIAN','SUPER_ADMIN','ADMIN')")
    public ApiResponse<BookDTO> adjustStock(@PathVariable Long id, @Valid @RequestBody StockAdjustRequest req) {
        Book book = bookService.adjustStock(id, req.getDelta());
        return ApiResponse.ok(bookConverter.toDTO(book));
    }

    private static BookStatus parseBookStatus(String s) {
        if (s == null || s.isBlank()) {
            return BookStatus.可借;
        }
        try {
            return BookStatus.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("INVALID_STATUS", "图书状态无效: " + s);
        }
    }
}
