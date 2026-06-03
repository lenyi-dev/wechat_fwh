package com.example.wechatassistant.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

public final class SignUtil {

    private SignUtil() {
    }

    public static boolean verify(String token, String signature, String timestamp, String nonce) {
        if (token == null || signature == null || timestamp == null || nonce == null) {
            return false;
        }
        String[] arr = new String[]{token, timestamp, nonce};
        Arrays.sort(arr);
        StringBuilder sb = new StringBuilder();
        for (String value : arr) {
            sb.append(value);
        }
        return sha1(sb.toString()).equalsIgnoreCase(signature);
    }

    private static String sha1(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                String current = Integer.toHexString(b & 0xff);
                if (current.length() == 1) {
                    hex.append('0');
                }
                hex.append(current);
            }
            return hex.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("SHA-1计算失败", ex);
        }
    }
}
