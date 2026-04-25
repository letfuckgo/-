package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 读者对外展示（不含密码等敏感字段）。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReaderDTO {

    private Long id;
    private String username;
    private String phone;
    private String email;
    /**
     * 如「读者」「图书管理员」「超级管理员」
     */
    private String role;
}
