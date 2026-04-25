package com.library.converter;

import com.library.dto.FineDTO;
import com.library.entity.Fine;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * {@link Fine} ↔ {@link FineDTO}（书名经 borrow → book 解析）。
 */
@Component
public class FineConverter {

    public FineDTO toDTO(Fine fine) {
        if (fine == null) {
            return null;
        }
        String bookName = null;
        if (fine.getBorrow() != null && fine.getBorrow().getBook() != null) {
            bookName = fine.getBorrow().getBook().getName();
        }
        return FineDTO.builder()
                .id(fine.getId())
                .bookName(bookName)
                .fineAmount(fine.getFineAmount())
                .fineTime(fine.getFineTime())
                .payStatus(fine.getPayStatus() != null ? fine.getPayStatus().name() : null)
                .build();
    }

    public List<FineDTO> toDTOList(List<Fine> fines) {
        if (fines == null) {
            return List.of();
        }
        return fines.stream().map(this::toDTO).toList();
    }
}
