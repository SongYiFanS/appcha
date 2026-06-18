package cn.ijiami.appcha.util;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/*** @ClassName MonthUtil
 * @Description TODO
 * @Author dds
 * @Date 2025/6/13 15:52
 */
public class MonthUtil {
    public static List<Integer> monthSort(Set<Integer> months) {
        List<Integer> resultData = new ArrayList<>();
        if (months.contains(12) && months.contains(1)) {
            resultData.add(12);
            //那么排序先在set中找11,10，9。直到下一位找不到为止
            for (int i = 11; i >= 1; i--) {
                if (!months.contains(i)) {
                    break;
                }
                resultData.add(i);
            }
            // resultData进行升序排序
            Collections.sort(resultData);
            Integer minMonth = resultData.get(0);
            // 获取出 resultData中小于minMonth的数据
            List<Integer> lessMinMonth = months.stream().filter(item -> item < minMonth)
                    .collect(Collectors.toList());
            // lessMinMonth 进行升序
            Collections.sort(lessMinMonth);
            // 把resultData与lessMinMonth租户到一起去
            resultData.addAll(lessMinMonth);
            System.out.println(resultData);
            return resultData;
        }
        // resultData升序排列
        resultData.addAll(months);
        Collections.sort(resultData);
        return resultData;
    }

    /**
     * 获取当前月份，倒推6个月的月份列表
     *
     * @return 包含当前月份及前5个月的列表，共6个月份
     */
    public static List<Integer> getLast6Months() {
        List<Integer> months = new ArrayList<>();
        LocalDate currentDate = LocalDate.now();

        // 倒推6个月，包括当前月
        for (int i = 1; i < 7; i++) {
            int month = currentDate.minusMonths(i).getMonthValue();
            months.add(month);
        }

        return months;
    }

    /**
     * 获取当前月份，倒推指定月数的月份列表
     *
     * @param monthsCount 要获取的月份数量
     * @return 包含指定月份数量的列表
     */
    public static List<Integer> getLastMonths(int monthsCount) {
        List<Integer> months = new ArrayList<>();
        LocalDate currentDate = LocalDate.now();

        // 倒推指定月数，包括当前月
        for (int i = 0; i < monthsCount; i++) {
            int month = currentDate.minusMonths(i).getMonthValue();
            months.add(month);
        }

        return months;
    }

    /**
     * 获取当前月 -1
     */
    public static int getCurrentMonth() {
        LocalDate currentDate = LocalDate.now();
        return currentDate.minusMonths(1).getMonthValue();
    }

    /**
     * 实现一个方法，传入当前月份需要-去的月份，返回对应的年份
     */
    public static int getYear(int month) {
        LocalDate currentDate = LocalDate.now();
        return currentDate.minusMonths(month).getYear();
    }


}
