package com.library.dao;

import com.library.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 图书分类数据访问。
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** 按分类名称精确查询 */
    Optional<Category> findByName(String name);

    /** 名称是否存在 */
    boolean existsByName(String name);

}
