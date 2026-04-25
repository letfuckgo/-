package com.library.entity.enums;

/**
 * 图书在架状态（与数据库字段 book.status 一致）。
 */
public enum BookStatus {
    /** 可正常借阅 */
    可借,
    /** 下架不可借 */
    下架
}
