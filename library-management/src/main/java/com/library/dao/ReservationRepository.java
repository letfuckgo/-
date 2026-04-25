package com.library.dao;

import com.library.entity.Reservation;
import com.library.entity.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 预约数据访问。
 */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /** 某读者预约记录 */
    @EntityGraph(attributePaths = {"book", "reader"})
    List<Reservation> findByReader_IdOrderByReserveTimeDesc(Long readerId);

    @EntityGraph(attributePaths = {"book", "reader"})
    Page<Reservation> findByReader_IdOrderByReserveTimeDesc(Long readerId, Pageable pageable);

    /** 某书的预约记录 */
    List<Reservation> findByBook_IdOrderByReserveTimeDesc(Long bookId);

    /** 读者对某书的预约 */
    List<Reservation> findByBook_IdAndReader_Id(Long bookId, Long readerId);

    /** 按状态 */
    List<Reservation> findByStatus(ReservationStatus status);

    /** 待处理且未过期的预约（expire_time 晚于指定时间） */
    List<Reservation> findByStatusAndExpireTimeAfter(ReservationStatus status, LocalDateTime after);

    /** 同一读者对同一图书的待处理预约数量（用于防重复预约） */
    long countByBook_IdAndReader_IdAndStatus(Long bookId, Long readerId, ReservationStatus status);

    /** 某书预约记录条数（删除图书前校验） */
    long countByBook_Id(Long bookId);

    @EntityGraph(attributePaths = {"book", "reader"})
    @Query("SELECT r FROM Reservation r WHERE r.id = :id")
    Optional<Reservation> findDetailById(@Param("id") Long id);
}
