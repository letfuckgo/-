package com.library.converter;

import com.library.dto.BorrowDTO;
import com.library.entity.Borrow;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * {@link Borrow} ↔ {@link BorrowDTO}（书名、读者名从关联实体解析）。
 */
@Component
public class BorrowConverter {

    public BorrowDTO toDTO(Borrow borrow) {
        if (borrow == null) {
            return null;
        }
        return BorrowDTO.builder()
                .id(borrow.getId())
                .bookName(borrow.getBook() != null ? borrow.getBook().getName() : null)
                .readerName(borrow.getReader() != null ? borrow.getReader().getUsername() : null)
                .borrowTime(borrow.getBorrowTime())
                .returnTime(borrow.getReturnTime())
                .status(borrow.getStatus() != null ? borrow.getStatus().name() : null)
                .build();
    }

    public List<BorrowDTO> toDTOList(List<Borrow> borrows) {
        if (borrows == null) {
            return List.of();
        }
        return borrows.stream().map(this::toDTO).toList();
    }
}
