package cn.ijiami.user.util;

import cn.hutool.crypto.SecureUtil;

/**
 * 用户工具类
 * @author wutao
 * @date 2023/3/30 19:05
 */
public class UserUtil {

    /**
     * 获取md5后密码
     * @param password 原始密码
     * @param salt md5盐值
     * @return
     */
    public static String md5Password(String password, String salt) {
        // 修改密码
        String md5Pwd = SecureUtil.md5(password).toLowerCase();
        return SecureUtil.md5(String.format("%s{%s}", md5Pwd, salt));
    }

//    public static void main(String[] args) throws Exception {
//        // 获取当前日期和时间
//        LocalDateTime now = LocalDateTime.now();
//        // 目标日期
//        LocalDateTime targetDate = LocalDateTime.of(2023, 6, 1, 0, 0);
//        // 计算剩余天数
//        long daysRemaining = now.until(targetDate, ChronoUnit.DAYS);
//        System.out.println("剩余天数: " + daysRemaining + "天");

//        // 假设有两个LocalDateTime对象
//        LocalDateTime startDateTime = LocalDateTime.of(2023, 8, 1, 12, 0); // 2023-08-01 12:00
//        LocalDateTime endDateTime = LocalDateTime.of(2023, 8, 10, 12, 0);   // 2023-08-10 12:00
//        // 计算时间间隔（天数）
//        long daysBetween = ChronoUnit.DAYS.between(startDateTime, endDateTime);
//        System.out.println("时间间隔（天数）: " + daysBetween + "天");
//    }
}
