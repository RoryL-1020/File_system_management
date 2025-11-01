package com.vsas.utils;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class PasswordUtils {
    // BCrypt加密的轮数 - 轮数越多越安全，但也越慢
    private static final int BCRYPT_ROUNDS = 12;

    /**
     * 把密码加密成hash值
     * 用BCrypt算法，这样就算数据库被偷了，黑客也看不到真实密码
     */
    public static String hashPassword(String password) {
        return BCrypt.withDefaults().hashToString(BCRYPT_ROUNDS, password.toCharArray());
    }

    /**
     * 验证用户输入的密码是不是正确的
     * 把输入的密码和数据库里的hash值对比
     */
    public static boolean verifyPassword(String password, String hash) {
        BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), hash);
        return result.verified;
    }

    /**
     * 检查密码强度是否合格
     * 密码规则（为了安全考虑，有点严格）：
     * - 至少8个字符（太短容易被破解）
     * - 必须以大写字母开头（增加复杂度）
     * - 必须包含小写字母（混合大小写）
     * - 必须包含至少一个数字（数字+字母更安全）
     * - 必须以特殊字符结尾 (!@#$%^&*)（再加一层保护）
     */
    public static boolean isPasswordStrong(String password) {
        // 先检查基本要求：不能为null，长度至少8位
        if (password == null || password.length() < 8) {
            return false;
        }

        // 检查第一个字符必须是大写字母
        if (!Character.isUpperCase(password.charAt(0))) {
            return false;
        }

        // 检查最后一个字符必须是特殊符号
        char lastChar = password.charAt(password.length() - 1);
        String specialChars = "!@#$%^&*";  // 允许的特殊字符列表
        if (specialChars.indexOf(lastChar) == -1) {
            return false;  // 末尾不是特殊字符，不合格
        }

        // 检查密码中是否包含小写字母和数字
        boolean hasLower = false;  // 标记是否有小写字母
        boolean hasDigit = false;  // 标记是否有数字

        // 遍历密码的每个字符进行检查
        for (char c : password.toCharArray()) {
            if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }

        // 只有同时包含小写字母和数字才算合格
        return hasLower && hasDigit;
    }
}
