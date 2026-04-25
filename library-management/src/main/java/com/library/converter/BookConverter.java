package com.library.converter;

import com.library.dto.BookDTO;
import com.library.entity.Book;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * {@link Book} ↔ {@link BookDTO}（对外仅暴露前端所需字段）。
 */
@Component
public class BookConverter {

    public BookDTO toDTO(Book book) {
        if (book == null) {
            return null;
        }
        return BookDTO.builder()
                .id(book.getId())
                .name(book.getName())
                .author(book.getAuthor())
                .publisher(book.getPublisher())
                .categoryName(book.getCategory() != null ? book.getCategory().getName() : null)
                .stock(book.getStock())
                .status(book.getStatus() != null ? book.getStatus().name() : null)
                .build();
    }

    public List<BookDTO> toDTOList(List<Book> books) {
        if (books == null) {
            return List.of();
        }
        return books.stream().map(this::toDTO).toList();
    }
}
