
package com.vsas.utils;

import java.io.Console;
import java.util.Scanner;

/**
 * 输入工具类 - 提供安全的密码输入功能
 */
public class InputUtils {
    // 私有构造函数 - 这是工具类，不需要实例化
    private InputUtils() {}

    /**
     * 读取密码 - 如果可能的话隐藏输入
     * 在真实终端环境下，密码输入会是星号或隐藏的（安全）
     * 在IDE或测试环境下，没有Console对象，所以只能明文显示（但会提示）
     */
    public static String readPassword(Scanner scanner, String prompt) {
        Console c = System.console();  // 尝试获取系统控制台
        if (c != null) {
            // 有Console - 可以隐藏密码输入（真实终端环境）
            char[] chars = c.readPassword("%s", prompt);
            return chars == null ? "" : new String(chars);
        } else {
            // 没有Console - 只能明文显示（IDE或测试环境）
            System.out.println(prompt + "(input not hidden here)");
            return scanner.nextLine();
        }
    }
}
