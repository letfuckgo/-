package com.library.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class BookCreateRequest {

    @NotNull
    private Long categoryId;

    @NotBlank
    private String name;

    @NotBlank
    private String author;

    private String publisher;
    private LocalDate publishDate;

    @NotNull
    @Min(0)
    private Integer initialStock;

    /** 可借 / 下架，默认可借 */
    private String status;
}
