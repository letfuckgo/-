package com.library.converter;

import com.library.dto.ReaderDTO;
import com.library.entity.Reader;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * {@link Reader} ↔ {@link ReaderDTO}（不包含 password）。
 */
@Component
public class ReaderConverter {

    public ReaderDTO toDTO(Reader reader) {
        if (reader == null) {
            return null;
        }
        return ReaderDTO.builder()
                .id(reader.getId())
                .username(reader.getUsername())
                .phone(reader.getPhone())
                .email(reader.getEmail())
                .role(reader.getRole() != null ? reader.getRole().name() : null)
                .build();
    }

    public List<ReaderDTO> toDTOList(List<Reader> readers) {
        if (readers == null) {
            return List.of();
        }
        return readers.stream().map(this::toDTO).toList();
    }
}
