package com.easyflow.engine.util;

public class NumberUtil {
    public static boolean isNumeric(String str) {
        try {
            // 尝试将字符串转换为Double类型
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            // 转换异常，说明不是数值
            return false;
        }
    }
}
