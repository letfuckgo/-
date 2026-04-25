package com.library.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码 MD5（32 位小写十六进制），与库中 reader.password 存储格式一致。
 */
public final class Md5Util {

    private Md5Util() {
    }

    public static String md5Hex(String plain) {
        if (plain == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 not available", e);
        }
    }

    public static boolean matches(String plain, String md5Hash) {
        if (md5Hash == null || plain == null) {
            return false;
        }
        return md5Hash.equalsIgnoreCase(md5Hex(plain));
    }
}
