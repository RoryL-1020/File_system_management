package com.vsas.utils;

import java.util.regex.Pattern;

/**
 * 验证工具类 - 负责验证邮箱、电话号码等格式
 * 用正则表达式来匹配，确保数据格式正确
 */
public final class ValidationUtils {
    // 私有构造函数 - 工具类不需要实例化
    private ValidationUtils() {}

    // 邮箱格式的正则表达式
    // 格式：字母数字@域名.后缀（比如：user@example.com）
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // 电话号码格式的正则表达式
    // 允许+号开头（国际号码），7-15位数字
    private static final Pattern PHONE =
            Pattern.compile("^\\+?[0-9]{7,15}$");

    /**
     * 检查邮箱格式是否有效
     * 返回true表示格式正确，false表示格式错误
     */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email).matches();
    }

    /**
     * 检查电话号码格式是否有效
     * 支持国际号码（+开头）和普通号码
     */
    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE.matcher(phone).matches();
    }

    /**
     * 要求邮箱必须有效，否则抛异常
     * 用于强制验证，如果不符合直接报错
     */
    public static void requireValidEmail(String email) {
        if (!isValidEmail(email)) throw new IllegalArgumentException("Invalid email format.");
    }

    /**
     * 要求电话号码必须有效，否则抛异常
     * 用于强制验证，如果不符合直接报错
     */
    public static void requireValidPhone(String phone) {
        if (!isValidPhone(phone)) throw new IllegalArgumentException(
                "Invalid phone format.");
    }
}
