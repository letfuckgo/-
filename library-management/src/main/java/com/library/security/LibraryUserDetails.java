package com.library.security;

import com.library.entity.enums.ReaderRole;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * 登录主体：读者账号带 readerId；管理员账号（admin 表）带 adminId、readerId 为空。
 */
@Getter
public class LibraryUserDetails implements UserDetails {

    private final Long readerId;
    private final Long adminId;
    private final String username;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;

    public LibraryUserDetails(Long readerId, Long adminId, String username, String password,
                              Collection<? extends GrantedAuthority> authorities) {
        this.readerId = readerId;
        this.adminId = adminId;
        this.username = username;
        this.password = password;
        this.authorities = authorities;
    }

    /** 图书管理员 / 超级管理员 / 后台管理员：可查看所有读者数据 */
    public boolean isStaff() {
        return authorities.stream().map(GrantedAuthority::getAuthority).anyMatch(a ->
                "ROLE_LIBRARIAN".equals(a) || "ROLE_SUPER_ADMIN".equals(a) || "ROLE_ADMIN".equals(a));
    }

    public static List<GrantedAuthority> authoritiesForReader(ReaderRole role) {
        String r = switch (role) {
            case 读者 -> "ROLE_READER";
            case 图书管理员 -> "ROLE_LIBRARIAN";
            case 超级管理员 -> "ROLE_SUPER_ADMIN";
        };
        return List.of(new SimpleGrantedAuthority(r));
    }

    public static List<GrantedAuthority> authoritiesForAdmin() {
        return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
