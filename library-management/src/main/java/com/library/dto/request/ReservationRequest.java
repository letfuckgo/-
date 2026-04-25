package com.library.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReservationRequest {

    /** 管理员代预约时指定；读者默认本人 */
    private Long readerId;

    @NotNull
    private Long bookId;

    /** 有效小时数，≤0 使用服务默认 */
    private Integer holdHours;
}
