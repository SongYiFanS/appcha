package cn.ijiami.appcha.util;


import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 日期工具类
 * @author zhaibo
 */
public class DateUtils {
    private static final Logger logger = LoggerFactory.getLogger(DateUtils.class);
    public static SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
    public static SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy/MM/dd");
    public static SimpleDateFormat sdf3 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    public static SimpleDateFormat sdf4 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
    public static SimpleDateFormat sdf5 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    public static SimpleDateFormat sdf6 = new SimpleDateFormat("yyyy-MM-dd");
    public static SimpleDateFormat sdf7 = new SimpleDateFormat("yyyy-MM");
    public static SimpleDateFormat sdf8 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
    public static SimpleDateFormat sdf9 = new SimpleDateFormat("MM-dd HH:mm");
    public static SimpleDateFormat sdf10 = new SimpleDateFormat("MM/dd");
    public static SimpleDateFormat sdf11 = new SimpleDateFormat("MM");

    public static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static DateTimeFormatter formatter3 = DateTimeFormatter.ofPattern("yyyy年M月");

    public static String day = "day";

    public static String week = "week";

    public static String month = "month";

    public static String year = "year";
    /**
     * 时间格式装换
     *
     * @param time            时间
     * @param beforeFormatter 当前时间格式
     * @param afterFormatter  期待的时间格式
     * @return
     */
    public static String timeFormatter(String time, SimpleDateFormat beforeFormatter, SimpleDateFormat afterFormatter) {
        try {
            int timeLength = 4;
            if (null == time || time.trim().length() < timeLength) {
                return null;
            }
            Date gpsUtcDate = null;
            try {
                gpsUtcDate = beforeFormatter.parse(time);
            } catch (ParseException e) {
                e.printStackTrace();
                logger.error(e.getMessage());
            }
            return afterFormatter.format(gpsUtcDate.getTime());
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
        }
        return null;
    }

    /**
     * @param strTime      时间字符串
     * @param strFormatter 时间字符串格式
     * @return
     */
    public static Date stringToDate(String strTime, SimpleDateFormat... strFormatter) {
        strTime = dateFormatConvert(strTime);
        Date gpsUtcDate = null;
        if (StringUtils.isNoneBlank(strTime)) {
            for (SimpleDateFormat simpleDateFormat : strFormatter) {
                try {
                    gpsUtcDate = simpleDateFormat.parse(strTime);
                    break;
                } catch (Exception e) {
                    e.printStackTrace();
                    logger.error(e.getMessage());
                }
            }
        }
        return gpsUtcDate;

    }

    public static Date stringToDate(String time) {
        Date parse = null;
        String dateTime = dateFormatConvert(time);
        if (StringUtils.isNotEmpty(dateTime) && !"".equals(dateTime)) {
            try {
                parse = sdf5.parse(dateTime);
            } catch (RuntimeException | ParseException e) {
                e.printStackTrace();
                logger.error(e.getMessage());
            }
        }
        return parse;
    }

    public static String dateFormatConvert(String time) {
        if (StringUtils.isNotEmpty(time) && !"".equals(time) && time.indexOf("T") > 0) {
            return time.replace("T", " ").substring(0, time.indexOf("."));
        }
        return time;
    }

    public static String dateFormatConvert1(String time) {
        if (StringUtils.isNotEmpty(time) && !"".equals(time)) {
            return time.substring(0, time.indexOf("T"));
        }
        return "";
    }

    public static List<Calendar> packDate(int size) {
        List<Calendar> dateList = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.add(Calendar.MONTH, -i);
            dateList.add(cal);
        }
        return dateList;
    }

    public static Date getOtherLastDay(){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.add(Calendar.DATE, -1);
        return calendar.getTime();
    }

    public static Date packDateByType(Date date,String dateType){
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        if(week.equals(dateType)){
            cal.add(Calendar.WEEK_OF_YEAR, -1);
        }else if (month.equals(dateType)) {
            //近30日
            cal.add(Calendar.DAY_OF_YEAR, -30);
        }
        return cal.getTime();
    }

    public static String dateFormatToDate(String time) {
        if (StringUtils.isNotBlank(time)) {
            return time.substring(0, time.indexOf("T"));
        }
        return "";
    }

    public static Long timeToLong(String time) {
        return Long.valueOf(time.replaceAll("[-\\s:]", ""));
    }


    /**
     * 封装当前时间往前日期
     *
     * @param size     往前个数
     * @param dateType day:天week:周month：月
     * @return
     */
    public static Calendar packDate(int size, String dateType) {
    	Calendar cal = Calendar.getInstance();
		if (day.equals(dateType)) {
			cal.add(Calendar.DAY_OF_YEAR, -(size + 1));
		} else if (week.equals(dateType)) {
			cal.add(Calendar.WEEK_OF_YEAR, -size);
		} else if (month.equals(dateType)) {
			cal.add(Calendar.MONTH, -size);
		}	else if (year.equals(dateType)) {
			cal.add(Calendar.YEAR, -size);
		}
		return cal;
    }

    public static void main(String[] args) {
    	Calendar packDate = packDate(2,"week");
    	String format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(packDate.getTime());
    	System.out.println(format);
	}



}
