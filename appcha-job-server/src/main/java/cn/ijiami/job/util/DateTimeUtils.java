package cn.ijiami.job.util;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

import org.apache.commons.lang3.StringUtils;

import cn.hutool.core.date.DateTime;
import cn.ijiami.job.constant.StrConstant;

/**
 * @author dzy
 * 时间工具类
 */
public class DateTimeUtils {

    public static SimpleDateFormat sdf8 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
    
    private static ThreadLocal<Map<String, DateFormat>> dateFormatThreadLocal = new ThreadLocal<Map<String, DateFormat>>();
    private static DateFormat getDateFormat(String pattern) {
        if (pattern==null || pattern.trim().length()==0) {
            throw new IllegalArgumentException("pattern cannot be empty.");
        }
        
        Map<String, DateFormat> dateFormatMap = dateFormatThreadLocal.get();
        if(dateFormatMap!=null && dateFormatMap.containsKey(pattern)){
        	DateFormat dateFormat = dateFormatMap.get(pattern);
        	dateFormatThreadLocal.remove();
            return dateFormat;
        }
        synchronized (dateFormatThreadLocal) {
            if (dateFormatMap == null) {
                dateFormatMap = new HashMap<>(16);
            }
            dateFormatMap.put(pattern, new SimpleDateFormat(pattern));
            dateFormatThreadLocal.set(dateFormatMap);
        }
        
        DateFormat dateFormat = dateFormatMap.get(pattern);
        dateFormatThreadLocal.remove();
        return dateFormat;
    }

    /**
     * es时间转为yyyy-MM-dd
     * @param time
     * @return
     */
    public static LocalDate dateFormatConvert(String time) {
        if(StringUtils.isEmpty(time)){
            return LocalDate.now();
        }
        if (StringUtils.isNotEmpty(time) && !"".equals(time)) {
            time =  time.substring(0, time.indexOf("T"));
        }
        LocalDate targetDate = LocalDate.parse(time, DateTimeFormatter.ISO_DATE);
        return targetDate;
    }


    /**
     * 计算两天相差多少天
     * @param startDate
     * @param endDate
     * @return
     */
    public static Long daysDifference(LocalDate startDate,LocalDate endDate){
        return ChronoUnit.DAYS.between(startDate,endDate);
    }

    /**
     * 计算两天相差多少月
     * @param startDate
     * @param endDate
     * @return
     */
    public static Long monthDifference(LocalDate startDate,LocalDate endDate){
        return ChronoUnit.MONTHS.between(startDate,endDate);
    }

    /**
     * 当前时间前6个月的月份
     * @return
     */
    public static List<Integer> getCurrentMonthList(){
        LocalDate today = LocalDate.now();
        int month = today.getMonth().getValue();
        List<Integer> list = new ArrayList<>();
        for(int i = 0; i < 6; i ++) {
            month = month - 1;
            if(month == 0){
                month = 12;
            }
            list.add(0,month);
        }
        return list;
    }

    /**
     * 获取6个月  key：年，value：月份集合 跨年
     * @return
     */
    public static Map<Integer, List<Integer>> getPreviousSixMonths() {
        Map<Integer, List<Integer>> result = new LinkedHashMap<>();
        LocalDate currentDate = LocalDate.now();
        YearMonth currentYearMonth = YearMonth.from(currentDate);

        // 获取过去6个月（包含当前月的前一个月开始，往前推6个）
        for (int i = 1; i <= 6; i++) {
            YearMonth previousMonth = currentYearMonth.minusMonths(i);
            int year = previousMonth.getYear();
            int month = previousMonth.getMonthValue();

            result.computeIfAbsent(year, k -> new ArrayList<>()).add(month);
        }
        // 对每个年份的月份列表进行排序（降序）
        result.forEach((year, months) -> months.sort(Collections.reverseOrder()));
        return result;
    }

    /**
     * 获取指定基准月前连续 n 个月的 year*100 + month 列表
     * @param baseOffsetMonths 基准月偏移量，例如 -2 表示上上月（相对当前月）
     * @param monthsCount      需要的连续月份数量
     * @return List<Integer>   格式：yyyyMM，例如 202601
     */
    public static List<Integer> getLastNMonths(int baseOffsetMonths, int monthsCount) {
        YearMonth end = YearMonth.now().plusMonths(baseOffsetMonths); // 基准月
        List<Integer> yearMonthList = new ArrayList<>();
        for (int i = monthsCount - 1; i >= 0; i--) {
            YearMonth ym = end.minusMonths(i);
            yearMonthList.add(ym.getYear() * 100 + ym.getMonthValue());
        }
        return yearMonthList;
    }


    /**
     * 计算当前时间与最早发布时间差的月份
     * @param startDate 首次出版时间
     */
    public static List<Integer> getMonthList(LocalDate startDate){
        LocalDate today = LocalDate.now();
        int month = today.getMonth().getValue();
        //判断首次出版时间是否早于当前时间的6个月之前的时间
        LocalDate oldSixMonth = today.minusMonths(6);
        int count = 0;
        if(startDate.isBefore(oldSixMonth)){
            count = 6;
        }else {
           count =  Integer.parseInt(String.valueOf(ChronoUnit.MONTHS.between(startDate, today) + 1));
        }

        List<Integer> list = new ArrayList<>();
        for(int i = 0; i < count; i ++) {
            month = month - 1;
            if(month == 0){
                month = 12;
            }
            list.add(0,month);
        }
        return list;
    }
    
    /**
     * 转换时间
     * @param time
     * @return
     */
    public static String transformTime(String time){
    	DateTime parse = null;
    	try {
    		if(null != time && time.contains(StrConstant.STR_T)) {
    			time = time.replace(StrConstant.STR_T, " ").substring(0, time.lastIndexOf(StrConstant.STR_POINT));
            }
    		parse = cn.hutool.core.date.DateUtil.parse(time);
		} catch (Exception e) {
			parse = cn.hutool.core.date.DateUtil.parse(time, "yyyy-MM-dd");
		}
    	if(null == parse) {
    		return null;
    	}
    	return formatEsDateTime(parse);
    }
    
    public static String formatEsDateTime(Date date){
        return format(date, StrConstant.ES_DATE_FORMAT);
    }

    // 新增一个string转localdatetime的工具类
    public static LocalDateTime string2LocalDateTime(String date) {
        return LocalDateTime.parse(date, DateTimeFormatter.ofPattern(StrConstant.ES_DATE_FORMAT));
    }

    /**
     * format date
     *
     * @param date
     * @param patten
     * @return
     */
    public static String format(Date date, String patten) {
        return getDateFormat(patten).format(date);
    }

    public static void main(String[] args) {
        LocalDate targetDate = LocalDate.parse("2023-12-31", DateTimeFormatter.ISO_DATE);

        // 获取当前日期（系统默认时区）
        LocalDate currentDate = LocalDate.now();
        System.out.println(ChronoUnit.DAYS.between(targetDate,currentDate));

        Long s = 7L;
        Long a = s/2;
        System.out.println(a);

        LocalDate date = LocalDate.now();
        System.out.println(date.getMonth().getValue());

        System.out.println(getCurrentMonthList());
        System.out.println(getCurrentMonthList().subList(0,getCurrentMonthList().size() - 1));
        System.out.println(currentDate.atTime(LocalTime.MIDNIGHT).atZone(ZoneId.of("UTC")).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")));
    }
}
