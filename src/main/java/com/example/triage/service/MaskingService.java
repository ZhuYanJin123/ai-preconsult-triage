package com.example.triage.service;

/**
 * 敏感信息脱敏工具：列表页对姓名和手机号做掩码，详情页医生有权限查看原文。
 */
public final class MaskingService {

    private MaskingService() {
    }

    public static String maskName(String name) {
        if (name == null || name.isBlank()) {
            return "-";
        }
        if (name.length() <= 2) {
            return name.charAt(0) + "*";
        }
        return name.charAt(0) + "*".repeat(name.length() - 1);
    }

    public static String maskPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return "-";
        }
        if (phone.length() == 11) {
            return phone.substring(0, 3) + "****" + phone.substring(7);
        }
        return phone.charAt(0) + "****" + phone.charAt(phone.length() - 1);
    }
}
