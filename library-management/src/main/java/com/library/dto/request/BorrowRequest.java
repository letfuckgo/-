package com.library.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BorrowRequest {

    /** 管理员代借时必填；读者自助借书可省略（默认本人） */
    private Long readerId;

    @NotNull
    private Long bookId;

    /** 借阅天数，≤0 时由服务使用默认值 */
    private Integer borrowDays;
}
