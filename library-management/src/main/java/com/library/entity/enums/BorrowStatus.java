package com.library.entity.enums;

/**
 * 借阅状态（与数据库字段 borrow.status 一致）。
 */
public enum BorrowStatus {
    未还,
    已还,
    超期;

    public static BorrowStatus fromValue(String value) {
        for (BorrowStatus s : BorrowStatus.values()) {
            if (s.name().equals(value)) {
                return s;
            }
        }
        throw new IllegalArgumentException("无效的状态值: " + value);
    }
}
