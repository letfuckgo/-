package com.library.security;

import com.library.dao.AdminRepository;
import com.library.dao.ReaderRepository;
import com.library.entity.Admin;
import com.library.entity.Reader;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 先按 reader 表查找，再按 admin 表查找（用户名全局唯一约定）。
 */
@Service
@RequiredArgsConstructor
public class LibraryUserDetailsService implements UserDetailsService {

    private final ReaderRepository readerRepository;
    private final AdminRepository adminRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return readerRepository.findByUsername(username)
                .map(this::toReaderDetails)
                .orElseGet(() -> adminRepository.findByUsername(username)
                        .map(this::toAdminDetails)
                        .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username)));
    }

    private LibraryUserDetails toReaderDetails(Reader r) {
        return new LibraryUserDetails(
                r.getId(),
                null,
                r.getUsername(),
                r.getPassword(),
                LibraryUserDetails.authoritiesForReader(r.getRole())
        );
    }

    private LibraryUserDetails toAdminDetails(Admin a) {
        return new LibraryUserDetails(

                null,
                a.getId(),
                a.getUsername(),
                a.getPassword(),
                LibraryUserDetails.authoritiesForAdmin()
        );
    }
}
