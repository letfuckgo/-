package com.library.service;

import com.library.entity.Reservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 预约：创建、取消、处理（图书可兑现时通知读者）。
 */
public interface ReservationService {

    /** 默认预约保留时长（小时） */
    int DEFAULT_HOLD_HOURS = 48;

    /**
     * 预约：图书须为可借状态；同一读者对同一书仅允许一笔「待处理」预约。
     *
     * @param holdHours 预约有效时长（小时），≤0 时使用 {@link #DEFAULT_HOLD_HOURS}
     */
    Reservation reserve(Long readerId, Long bookId, int holdHours);

    /**
     * 取消预约：读者仅能取消本人；{@code staffOverride=true} 时管理员可取消任意待处理预约。
     */
    Reservation cancel(Long requesterReaderId, Long reservationId, boolean staffOverride);

    /**
     * 处理预约：管理员在图书有库存时确认预约完成，并触发对读者的通知（当前为日志占位，可接邮件/短信）。
     */
    Reservation processReservation(Long reservationId);

    /** 某读者的预约记录（预约时间倒序） */
    List<Reservation> listByReader(Long readerId);

    Page<Reservation> pageByReader(Long readerId, Pageable pageable);
}
