package cn.ijiami.common.util;

public class ScoreUtil {


    public static String transScore(Integer score) {
        // 空值 → 返回 99
        if (score == null) {
            return "";
        }

        if (score >= 90) {
            return "优秀"; // 优秀
        } else if (score>=80) {
            return "良好"; // 良好
        } else if (score>=60) {
            return "一般"; // 一般
        } else {
            return "较差"; // 较差
        }
    }
}