package com.library.dao;

import com.library.entity.Book;
import com.library.entity.enums.BookStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 图书数据访问。
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    /** 列表/详情 DTO 需要分类名称时预加载 category */
    @EntityGraph(attributePaths = {"category"})
    @Query("SELECT b FROM Book b")
    List<Book> findAllWithCategory();

    @EntityGraph(attributePaths = {"category"})
    @Query("SELECT b FROM Book b")
    Page<Book> findAllWithCategory(Pageable pageable);

    @EntityGraph(attributePaths = {"category"})
    @Query("SELECT b FROM Book b WHERE b.id = :id")
    Optional<Book> findDetailById(@Param("id") Long id);

    /** 按书名模糊查询（忽略大小写） */
    @EntityGraph(attributePaths = {"category"})
    List<Book> findByNameContainingIgnoreCase(String namePart);

    @EntityGraph(attributePaths = {"category"})
    Page<Book> findByNameContainingIgnoreCase(String namePart, Pageable pageable);

    /** 按作者模糊查询 */
    List<Book> findByAuthorContainingIgnoreCase(String authorPart);

    /** 某分类下的全部图书 */
    @EntityGraph(attributePaths = {"category"})
    List<Book> findByCategory_Id(Long categoryId);

    @EntityGraph(attributePaths = {"category"})
    Page<Book> findByCategory_Id(Long categoryId, Pageable pageable);

    /** 按在架状态查询 */
    List<Book> findByStatus(BookStatus status);

    /** 可借且库存大于 0（业务常用） */
    List<Book> findByStatusAndStockGreaterThan(BookStatus status, int minStock);

    /** 按书名与分类组合筛选 */
    @Query("SELECT b FROM Book b JOIN FETCH b.category c WHERE LOWER(b.name) LIKE LOWER(CONCAT('%', :kw, '%')) AND c.id = :categoryId")
    List<Book> searchByNameAndCategory(@Param("kw") String keyword, @Param("categoryId") Long categoryId);

    @EntityGraph(attributePaths = {"category"})
    Page<Book> findByCategory_IdAndNameContainingIgnoreCase(Long categoryId, String namePart, Pageable pageable);
}
