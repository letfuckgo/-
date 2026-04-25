package com.library.service.impl;

import com.library.dao.FineRepository;
import com.library.dao.ReaderRepository;
import com.library.entity.Fine;
import com.library.entity.enums.PayStatus;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.service.FineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 罚款业务实现。
 */
@Service
@RequiredArgsConstructor
public class FineServiceImpl implements FineService {

    private final FineRepository fineRepository;
    private final ReaderRepository readerRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Fine> listByReader(Long readerId) {
        if (!readerRepository.existsById(readerId)) {
            throw new ResourceNotFoundException("读者不存在: " + readerId);
        }
        return fineRepository.findByReaderIdOrderByFineTimeDesc(readerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Fine> listUnpaidByReader(Long readerId) {
        if (!readerRepository.existsById(readerId)) {
            throw new ResourceNotFoundException("读者不存在: " + readerId);
        }
        return fineRepository.findUnpaidByReaderId(readerId, PayStatus.未支付);
    }

    @Override
    @Transactional
    public Fine payFine(Long readerId, Long fineId) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new ResourceNotFoundException("罚款记录不存在: " + fineId));
        if (!fine.getBorrow().getReader().getId().equals(readerId)) {
            throw new BusinessException("FORBIDDEN", "无权支付该罚款记录");
        }
        if (fine.getPayStatus() == PayStatus.已支付) {
            throw new BusinessException("ALREADY_PAID", "该罚款已支付");
        }
        fine.setPayStatus(PayStatus.已支付);
        return fineRepository.save(fine);
    }
}
