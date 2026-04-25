package com.library.service.impl;

import com.library.dao.BookRepository;
import com.library.dao.ReaderRepository;
import com.library.dao.ReservationRepository;
import com.library.entity.Book;
import com.library.entity.Reader;
import com.library.entity.Reservation;
import com.library.entity.enums.BookStatus;
import com.library.entity.enums.ReservationStatus;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约业务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;

    @Override
    @Transactional
    public Reservation reserve(Long readerId, Long bookId, int holdHours) {
        int hours = holdHours > 0 ? holdHours : DEFAULT_HOLD_HOURS;
        Reader reader = readerRepository.findById(readerId)
                .orElseThrow(() -> new ResourceNotFoundException("读者不存在: " + readerId));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("图书不存在: " + bookId));
        if (book.getStatus() != BookStatus.可借) {
            throw new BusinessException("BOOK_NOT_RESERVABLE", "图书已下架或不可预约");
        }
        if (reservationRepository.countByBook_IdAndReader_IdAndStatus(
                bookId, readerId, ReservationStatus.待处理) > 0) {
            throw new BusinessException("DUPLICATE_RESERVATION", "已存在待处理的预约，请勿重复提交");
        }
        LocalDateTime now = LocalDateTime.now();
        Reservation reservation = Reservation.builder()
                .reader(reader)
                .book(book)
                .reserveTime(now)
                .expireTime(now.plusHours(hours))
                .status(ReservationStatus.待处理)
                .build();
        Reservation saved = reservationRepository.save(reservation);
        return reservationRepository.findDetailById(saved.getId()).orElse(saved);
    }

    @Override
    @Transactional
    public Reservation cancel(Long requesterReaderId, Long reservationId, boolean staffOverride) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("预约不存在: " + reservationId));
        if (!staffOverride) {
            if (requesterReaderId == null || !reservation.getReader().getId().equals(requesterReaderId)) {
                throw new BusinessException("FORBIDDEN", "无权取消该预约");
            }
        }
        if (reservation.getStatus() != ReservationStatus.待处理) {
            throw new BusinessException("INVALID_STATE", "仅待处理状态的预约可取消");
        }
        reservation.setStatus(ReservationStatus.已取消);
        Reservation saved = reservationRepository.save(reservation);
        return reservationRepository.findDetailById(saved.getId()).orElse(saved);
    }

    @Override
    @Transactional
    public Reservation processReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("预约不存在: " + reservationId));
        if (reservation.getStatus() != ReservationStatus.待处理) {
            throw new BusinessException("INVALID_STATE", "仅待处理预约可处理");
        }
        if (reservation.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("RESERVATION_EXPIRED", "预约已过期");
        }
        Book book = bookRepository.findById(reservation.getBook().getId())
                .orElseThrow(() -> new ResourceNotFoundException("图书不存在"));
        if (book.getStock() == null || book.getStock() < 1) {
            throw new BusinessException("INSUFFICIENT_STOCK", "库存不足，暂无法兑现预约，请待补货后再处理");
        }
        Reader reader = reservation.getReader();
        reservation.setStatus(ReservationStatus.已完成);
        Reservation saved = reservationRepository.save(reservation);
        log.info("[预约通知] 图书《{}》已到货，请通知读者: {} | 邮箱: {} | 手机: {}",
                book.getName(), reader.getUsername(), reader.getEmail(), reader.getPhone());
        return reservationRepository.findDetailById(saved.getId()).orElse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> listByReader(Long readerId) {
        if (!readerRepository.existsById(readerId)) {
            throw new ResourceNotFoundException("读者不存在: " + readerId);
        }
        return reservationRepository.findByReader_IdOrderByReserveTimeDesc(readerId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Reservation> pageByReader(Long readerId, Pageable pageable) {
        if (!readerRepository.existsById(readerId)) {
            throw new ResourceNotFoundException("读者不存在: " + readerId);
        }
        return reservationRepository.findByReader_IdOrderByReserveTimeDesc(readerId, pageable);
    }
}
