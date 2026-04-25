package com.library.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分页结果（与 Spring {@link Page} 对齐，便于前端使用）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    private List<T> content;
    private long totalElements;
    private int totalPages;
    /** 当前页，从 0 开始 */
    private int page;
    private int size;
    private boolean empty;

    public static <E, T> PageResult<T> map(Page<E> page, Function<E, T> mapper) {
        List<T> list = page.getContent().stream().map(mapper).collect(Collectors.toList());
        return new PageResult<>(
                list,
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize(),
                page.isEmpty()
        );
    }
}
