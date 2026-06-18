package cn.ijiami.appcha.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author liwei
 * @since 2025/03/01
 * @version 1.0
 * <p>
 *     时间格式化
 * </p>
 */
public class DateFormatConverter {
    public static String convertUpdateTime(String updateTime) throws ParseException {
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = inputFormat.parse(updateTime);
        return outputFormat.format(date);
    }
}
