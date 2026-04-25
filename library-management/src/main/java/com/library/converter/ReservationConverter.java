package com.library.converter;

import com.library.dto.ReservationDTO;
import com.library.entity.Reservation;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * {@link Reservation} ↔ {@link ReservationDTO}。
 */
@Component
public class ReservationConverter {

    public ReservationDTO toDTO(Reservation reservation) {
        if (reservation == null) {
            return null;
        }
        return ReservationDTO.builder()
                .id(reservation.getId())
                .bookName(reservation.getBook() != null ? reservation.getBook().getName() : null)
                .reserveTime(reservation.getReserveTime())
                .expireTime(reservation.getExpireTime())
                .status(reservation.getStatus() != null ? reservation.getStatus().name() : null)
                .build();
    }

    public List<ReservationDTO> toDTOList(List<Reservation> reservations) {
        if (reservations == null) {
            return List.of();
        }
        return reservations.stream().map(this::toDTO).toList();
    }
}
