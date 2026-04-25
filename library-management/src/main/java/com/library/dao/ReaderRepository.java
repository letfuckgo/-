package com.library.dao;

import com.library.entity.Reader;
import com.library.entity.enums.ReaderRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 读者数据访问。
 */
public interface ReaderRepository extends JpaRepository<Reader, Long> {

    /** 登录名唯一查询 */
    Optional<Reader> findByUsername(String username);

    boolean existsByUsername(String username);

    /** 按角色查询 */
    List<Reader> findByRole(ReaderRole role);
}
