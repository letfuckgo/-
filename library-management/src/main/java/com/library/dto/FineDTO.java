package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 罚款对外展示（书名经借阅关联解析）。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FineDTO {

    private Long id;
    private String bookName;
    private BigDecimal fineAmount;
    private LocalDateTime fineTime;
    private String payStatus;
}
