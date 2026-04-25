package com.library.service;

import com.library.dto.ReaderDTO;
import com.library.entity.Reader;
import com.library.entity.enums.ReaderRole;
import com.library.exception.BusinessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 读者：注册、登录（MD5）、资料修改、分页列表（管理端）。
 */
public interface ReaderService {

    /**
     * 注册：用户名唯一，密码以 MD5 入库。
     *
     * @throws com.library.exception.BusinessException 用户名已存在或参数非法
     */
    Reader register(String username, String password, String phone, String email, ReaderRole role);

    /**
     * 登录：MD5 比对密码。
     *
     * @return 读者实体（调用方勿直接序列化到前端，请转 {@link ReaderDTO}）
     * @throws com.library.exception.BusinessException 用户名或密码错误
     */
    Reader login(String username, String password);

    /**
     * 登录并返回脱敏后的 DTO。
     */
    ReaderDTO loginAsDto(String username, String password);

    /**
     * 修改联系方式（不含密码）。
     */
    Reader updateProfile(Long readerId, String phone, String email);

    /** 分页：全量读者（仅管理端使用） */
    Page<Reader> pageReaders(Pageable pageable);
    /**
     * 删除读者（仅管理员可调用）
     * @param id 读者ID
     * @throws BusinessException 如果读者不存在
     */
    void deleteReader(Long id);

}
