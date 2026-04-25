package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图书对外展示（不含分类实体与内部时间戳）。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO {

    private Long id;
    private String name;
    private String author;
    private String publisher;
    /** 分类名称 */
    private String categoryName;
    private Integer stock;
    /** 与库中一致的中文状态，如「可借」「下架」 */
    private String status;
}
