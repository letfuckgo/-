package com.library.service.impl;

import com.library.converter.ReaderConverter;
import com.library.dao.ReaderRepository;
import com.library.dto.ReaderDTO;
import com.library.entity.Reader;
import com.library.entity.enums.ReaderRole;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.service.ReaderService;
import com.library.util.Md5Util;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 读者业务实现。
 */
@Service
@RequiredArgsConstructor
public class ReaderServiceImpl implements ReaderService {

    private final ReaderRepository readerRepository;
    private final ReaderConverter readerConverter;

    @Override
    @Transactional
    public Reader register(String username, String password, String phone, String email, ReaderRole role) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new BusinessException("INVALID_PARAM", "用户名和密码不能为空");
        }
        if (readerRepository.existsByUsername(username.trim())) {
            throw new BusinessException("USERNAME_EXISTS", "用户名已存在");
        }
        Reader reader = Reader.builder()
                .username(username.trim())
                .password(Md5Util.md5Hex(password))
                .phone(phone)
                .email(email)
                .role(role != null ? role : ReaderRole.读者)
                .build();
        return readerRepository.save(reader);
    }

    @Override
    @Transactional(readOnly = true)
    public Reader login(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new BusinessException("INVALID_PARAM", "用户名和密码不能为空");
        }
        Reader reader = readerRepository.findByUsername(username.trim())
                .orElseThrow(() -> new BusinessException("LOGIN_FAILED", "用户名或密码错误"));
        if (!Md5Util.matches(password, reader.getPassword())) {
            throw new BusinessException("LOGIN_FAILED", "用户名或密码错误");
        }
        return reader;
    }

    @Override
    @Transactional(readOnly = true)
    public ReaderDTO loginAsDto(String username, String password) {
        Reader reader = login(username, password);
        return readerConverter.toDTO(reader);
    }

    @Override
    @Transactional
    public Reader updateProfile(Long readerId, String phone, String email) {
        Reader reader = readerRepository.findById(readerId)
                .orElseThrow(() -> new ResourceNotFoundException("读者不存在: " + readerId));
        reader.setPhone(phone);
        reader.setEmail(email);
        return readerRepository.save(reader);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Reader> pageReaders(Pageable pageable) {
        return readerRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public void deleteReader(Long id) {
        // 使用 BusinessException 替代 ResourceNotFoundException
        Reader reader = readerRepository.findById(id)
                .orElseThrow(() -> new BusinessException("READER_NOT_FOUND", "读者不存在，id: " + id));

        // 可选：业务约束检查，例如是否有未还图书
        // if (hasActiveLoans(reader)) {
        //     throw new BusinessException("CANNOT_DELETE", "该读者还有未归还的图书，无法删除");
        // }

        readerRepository.delete(reader);
    }
}
