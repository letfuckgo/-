package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 借阅对外展示（书名、读者名便于列表展示；不含 actualReturnTime 等可按需扩展）。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BorrowDTO {

    private Long id;
    private String bookName;
    /** 使用读者登录名作为展示名 */
    private String readerName;
    private LocalDateTime borrowTime;
    /** 应还时间 */
    private LocalDateTime returnTime;
    private String status;
}
