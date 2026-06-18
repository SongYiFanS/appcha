package cn.ijiami.appcha.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/**
 * @author syf
 * @date 2025-7-31 17:02
 */

public class CalculateUtils {

    /**
     * 计算得分
     *
     * @param currentValue
     * @param map
     * @return
     */
    public static double calculateScore(long currentValue, Map<String, Long> map) {
        long min = map.getOrDefault("minValue", 0L);
        long max = map.getOrDefault("maxValue", 0L);
        if (max == min) {
            // 避免除以0
            return 0;
        }
        // 四舍五入保留 4 位小数
        BigDecimal numerator = BigDecimal.valueOf(currentValue - min);
        BigDecimal denominator = BigDecimal.valueOf(max - min);
        BigDecimal score = numerator
                .divide(denominator, 10, RoundingMode.HALF_UP) // 先保留足够精度
                .multiply(BigDecimal.valueOf(100))
                .setScale(4, RoundingMode.HALF_UP); // 再保留4位小数
        return score.doubleValue();
    }

    public static BigDecimal calculateAdvantagePercent(long rank, long total) {
        if (total <= 0 || rank <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal rankMinusOne = BigDecimal.valueOf(rank - 1);
        BigDecimal totalDecimal = BigDecimal.valueOf(total);
        // (1 - (rank - 1) / total)
        BigDecimal fraction = BigDecimal.ONE.subtract(
                rankMinusOne.divide(totalDecimal, 10, RoundingMode.HALF_UP)
        );
        BigDecimal percent = fraction.multiply(BigDecimal.valueOf(100));
        // 不保留小数
        return percent.setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * 判断 listA 是否包含 listB 中的任意一个元素
     */
    public static boolean containsAny(List<String> listA, List<String> listB) {
        if (listA == null || listB == null) {
            return true;
        }
        for (String element : listB) {
            if (listA.contains(element)) {
                return false; // 只要命中一个
            }
        }
        return true;
    }

}
