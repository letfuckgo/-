package com.library.service.impl;

import com.library.dao.BorrowRepository;
import com.library.dao.FineRepository;
import com.library.entity.Borrow;
import com.library.entity.Fine;
import com.library.entity.enums.BorrowStatus;
import com.library.entity.enums.PayStatus;
import com.library.service.OverdueFineSchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * 每日按「应还日 → 当前日期」的天数 × 1 元维护罚款；已支付记录不覆盖。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OverdueFineSchedulerServiceImpl implements OverdueFineSchedulerService {

    private final BorrowRepository borrowRepository;
    private final FineRepository fineRepository;

    @Override
    @Transactional
    public void processOverdueBorrows() {
        LocalDateTime now = LocalDateTime.now();
        List<Borrow> overdue = borrowRepository.findByStatusAndReturnTimeBefore(BorrowStatus.未还, now);
        int created = 0;
        int updated = 0;
        for (Borrow borrow : overdue) {
            long days = ChronoUnit.DAYS.between(borrow.getReturnTime().toLocalDate(), now.toLocalDate());
            if (days <= 0) {
                continue;
            }
            BigDecimal amount = BigDecimal.valueOf(days);
            Optional<Fine> opt = fineRepository.findByBorrow_Id(borrow.getId());
            if (opt.isEmpty()) {
                fineRepository.save(Fine.builder()
                        .borrow(borrow)
                        .fineAmount(amount)
                        .fineTime(now)
                        .payStatus(PayStatus.未支付)
                        .build());
                created++;
            } else {
                Fine f = opt.get();
                if (f.getPayStatus() == PayStatus.已支付) {
                    continue;
                }
                f.setFineAmount(amount);
                f.setFineTime(now);
                fineRepository.save(f);
                updated++;
            }
        }
        log.info("超期罚款任务完成：未还超期记录 {} 条，新建罚款 {} 条，更新金额 {} 条",
                overdue.size(), created, updated);
    }
}
