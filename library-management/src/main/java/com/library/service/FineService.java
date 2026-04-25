package com.library.service;

import com.library.entity.Fine;

import java.util.List;

/**
 * 罚款：查询读者罚款、标记已支付。
 */
public interface FineService {

    /** 读者全部罚款（时间倒序） */
    List<Fine> listByReader(Long readerId);

    /** 读者未支付罚款 */
    List<Fine> listUnpaidByReader(Long readerId);

    /** 支付罚款：校验归属读者后更新 pay_status */
    Fine payFine(Long readerId, Long fineId);
}
