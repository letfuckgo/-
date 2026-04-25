package com.library.dao;

import com.library.entity.Fine;
import com.library.entity.enums.PayStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 罚款数据访问。
 */
public interface FineRepository extends JpaRepository<Fine, Long> {

    /** 按借阅主键查罚款（一对一） */
    Optional<Fine> findByBorrow_Id(Long borrowId);

    /** 按支付状态 */
    List<Fine> findByPayStatus(PayStatus payStatus);

    /** 某读者名下未支付罚款（通过借阅关联读者） */
    @Query("SELECT f FROM Fine f JOIN FETCH f.borrow b JOIN FETCH b.book WHERE b.reader.id = :readerId AND f.payStatus = :unpaid ORDER BY f.fineTime DESC")
    List<Fine> findUnpaidByReaderId(
            @Param("readerId") Long readerId,
            @Param("unpaid") PayStatus unpaid);

    /** 某读者全部罚款（按罚款时间倒序），预加载借阅与图书 */
    @Query("SELECT f FROM Fine f JOIN FETCH f.borrow b JOIN FETCH b.book WHERE b.reader.id = :readerId ORDER BY f.fineTime DESC")
    List<Fine> findByReaderIdOrderByFineTimeDesc(@Param("readerId") Long readerId);
}
