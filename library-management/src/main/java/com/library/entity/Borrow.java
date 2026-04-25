package com.library.entity;

import com.library.entity.enums.BorrowStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 借阅记录（与触发器配合维护库存与超期罚款）。
 */
@Entity
@Table(name = "borrow")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Borrow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reader_id", nullable = false)
    private Reader reader;

    @Column(name = "borrow_time", nullable = false)
    private LocalDateTime borrowTime;

    /** 应还时间 */
    @Column(name = "return_time", nullable = false)
    private LocalDateTime returnTime;

    @Column(name = "actual_return_time")
    private LocalDateTime actualReturnTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BorrowStatus status;

    @OneToOne(mappedBy = "borrow", fetch = FetchType.LAZY)
    private Fine fine;

    @PrePersist
    void prePersist() {
        if (status == null) {
            status = BorrowStatus.未还;
        }
    }
}
