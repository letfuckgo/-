package com.library.security;

import com.library.util.Md5Util;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 与库中 MD5（32 位小写十六进制）存储格式一致。
 */
public class Md5PasswordEncoder implements PasswordEncoder {

    @Override
    public String encode(CharSequence rawPassword) {
        return Md5Util.md5Hex(rawPassword.toString());
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return Md5Util.matches(rawPassword.toString(), encodedPassword);
    }

}
