package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 热门图书：按借阅次数统计。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PopularBookDTO {

    private Long bookId;
    private String bookName;
    private String author;
    private Long borrowCount;
}
