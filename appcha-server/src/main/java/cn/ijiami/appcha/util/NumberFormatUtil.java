package cn.ijiami.appcha.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NumberFormatUtil {

    /**
     * >= 1000亿 → 万亿
     * >= 10亿  → 亿
     * >= 1万   → 万
     */
    public static String formatNumber(String num) {
        if (num == null || num.isEmpty()) return "0";

        BigDecimal number = new BigDecimal(num);

        // 1000亿 = 100 * 1000 * 1000 * 1000
        BigDecimal WAN_YI = new BigDecimal("100000000000");
        // 10亿 = 100 * 1000 * 1000
        BigDecimal YI = new BigDecimal("100000000");
        BigDecimal WAN = new BigDecimal("10000");

        if (number.compareTo(WAN_YI) >= 0) {
            return number.divide(WAN_YI, 2, RoundingMode.HALF_UP) + "万亿";
        }
        if (number.compareTo(YI) >= 0) {
            return number.divide(YI, 2, RoundingMode.HALF_UP) + "亿";
        }
        if (number.compareTo(WAN) >= 0) {
            return number.divide(WAN, 2, RoundingMode.HALF_UP) + "万";
        }
        return number.stripTrailingZeros().toPlainString();
    }

    // 支持 long / int 类型
    public static String formatNumber(long num) {
        return formatNumber(String.valueOf(num));
    }

    public static void main(String[] args) {
        System.out.println(formatNumber(123));                // 123
        System.out.println(formatNumber(12345));              // 1.23万
        System.out.println(formatNumber(123456789));          // 1.23亿
        System.out.println(formatNumber(111960208389L));
    }
}