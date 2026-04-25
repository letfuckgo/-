package com.library.dao;

import com.library.entity.Borrow;
import com.library.entity.enums.BorrowStatus;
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
 * 借阅数据访问。
 */
public interface BorrowRepository extends JpaRepository<Borrow, Long> {

    /** 某读者的全部借阅记录（按借出时间倒序），预加载图书与读者供 DTO 转换 */
    @EntityGraph(attributePaths = {"book", "reader"})
    List<Borrow> findByReader_IdOrderByBorrowTimeDesc(Long readerId);

    @EntityGraph(attributePaths = {"book", "reader"})
    Page<Borrow> findByReader_IdOrderByBorrowTimeDesc(Long readerId, Pageable pageable);

    /** 某图书的借阅记录 */
    List<Borrow> findByBook_IdOrderByBorrowTimeDesc(Long bookId);

    /** 按状态查询 */
    List<Borrow> findByStatus(BorrowStatus status);

    /**
     * 未归还且应还时间早于指定时间 —— 用于查询「应还日已过仍未还」的超期候选记录。
     */
    List<Borrow> findByStatusAndReturnTimeBefore(BorrowStatus status, LocalDateTime deadline);

    /**
     * 查询超期借阅：状态为「未还」且应还时间早于当前时刻。
     */
    default List<Borrow> findOverdueUnreturned(LocalDateTime now) {
        return findByStatusAndReturnTimeBefore(BorrowStatus.未还, now);
    }

    /** 某读者未归还的借阅 */
    List<Borrow> findByReader_IdAndStatus(Long readerId, BorrowStatus status);

    /** 某书当前未归还的借阅条数（通常 0 或 1，视业务规则） */
    long countByBook_IdAndStatus(Long bookId, BorrowStatus status);

    /** 某书关联借阅条数（删除图书前校验） */
    long countByBook_Id(Long bookId);

    /** 详情（含图书、读者）供还书后 DTO 转换 */
    @EntityGraph(attributePaths = {"book", "reader"})
    @Query("SELECT b FROM Borrow b WHERE b.id = :id")
    Optional<Borrow> findBorrowDetailById(@Param("id") Long id);

    /** 按图书聚合借阅次数，用于热门 TOP N（按次数降序） */
    @Query("SELECT b.book.id, COUNT(b) FROM Borrow b GROUP BY b.book.id ORDER BY COUNT(b) DESC")
    List<Object[]> countBorrowsGroupByBook(Pageable pageable);
    Page<Borrow> findByStatus(BorrowStatus status, Pageable pageable);
}
