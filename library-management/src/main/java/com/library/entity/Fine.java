package com.library.entity;

import com.library.entity.enums.PayStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 罚款记录（与借阅一对一，外键 borrow_id）。
 */
@Entity
@Table(name = "fine")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "borrow_id", nullable = false, unique = true)
    private Borrow borrow;

    @Column(name = "fine_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal fineAmount;

    @Column(name = "fine_time", nullable = false)
    private LocalDateTime fineTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "pay_status", nullable = false, length = 20)
    private PayStatus payStatus;

    @PrePersist
    void prePersist() {
        if (payStatus == null) {
            payStatus = PayStatus.未支付;
        }
        if (fineTime == null) {
            fineTime = LocalDateTime.now();
        }
    }
}
