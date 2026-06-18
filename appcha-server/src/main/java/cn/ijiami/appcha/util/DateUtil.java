package cn.ijiami.appcha.util;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

/*** @ClassName DateUtil
 * @Description TODO
 * @Author dds
 * @Date 2025/6/18 16:18
 */
public class DateUtil {
    private static DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX");
    private static DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    public static String buildUpdateTime(String time) {
        OffsetDateTime utcTime;
        try {
            utcTime = OffsetDateTime.parse(time, inputFormatter);
        }catch (Exception e){
            utcTime = OffsetDateTime.now();
        }
        return utcTime.format(outputFormatter);
    }
}
