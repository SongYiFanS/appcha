package cn.ijiami.appcha.util.edvi;

import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 动态排名工具
 *
 * @author moxiaoning
 * @date 2025/2/27
 */
public class DynamicSortUtils {

    private static DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX");
    private static DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 公式计算排名
     *
     * @param ranking 名次
     * @param total   总数
     * @return double
     * @author mxn
     * @date 17:50 2025/2/26
     **/
    public static double calculatePercentage(Integer ranking, int total) {
        if (ranking == null || total == 0) {
            return 0.0;
        }
        double percentage = (1 - (ranking - 1.0) / total) * 100;
        return Math.round(percentage * 100.0) / 100.0;
    }

    /**
     * 计算分数公式
     *
     * @param ranking
     * @param total
     * @return int
     * @author mxn
     * @date 18:31 2025/2/26
     **/
    public static int calculateScore(Integer ranking, int total) {
        if (ranking == null || ranking <= 0 || total <= 0) {
            return 0;
        }

        if (ranking == 100) {
           return ranking;
        }

        double rawScore = (1 - (ranking - 1.0) / total) * 100;

        return (int) Math.round(rawScore);
    }

    /**
     * 通用排序条件构造器
     *
     * @author mxn
     * @date 16:39 2025/2/26
     **/
    public static class SortCriteria<T, U extends Comparable<? super U>> {
        private final Function<T, U> keyExtractor;
        private boolean reversed = false;

        public SortCriteria(Function<T, U> keyExtractor) {
            this.keyExtractor = keyExtractor;
        }

        public SortCriteria<T, U> reversed() {
            this.reversed = true;
            return this;
        }

        public Comparator<T> build() {
            Comparator<T> comparator = Comparator.comparing(keyExtractor);
            return reversed ? comparator.reversed() : comparator;
        }
    }

    /**
     * 公司对象集合动态排序执行器
     *
     * @param list         排序对象集合
     * @param registerTime 注册时间参数 用于统一维度
     * @param comparators  排序构造器
     * @return java.util.Map<java.lang.String, java.lang.Integer> 排名map
     * @author mxn
     * @date 16:50 2025/2/26
     **/
    @SafeVarargs
    public static Map<String, Integer> dynamicSortByCompanyList(List<EsCompanyLifeIndex> list, String registerTime, Comparator<EsCompanyLifeIndex>... comparators) {
        // 主排序逻辑改造
        Comparator<EsCompanyLifeIndex> fixedComparator = Comparator.comparing(
                (EsCompanyLifeIndex e) -> Period.between(
                        convertLocalDate(e.getRegisterTime()),
                        convertLocalDate(registerTime)
                ).getYears(),
                Comparator.nullsLast(Comparator.naturalOrder())
        ).reversed();

        //动态添加其他排序条件
        for (Comparator<EsCompanyLifeIndex> comparator : comparators) {
            fixedComparator = fixedComparator.thenComparing(comparator);
        }

        // 添加注册时间排序（兼容空值）
        fixedComparator = fixedComparator.thenComparing(
                Comparator.comparing(
                        (EsCompanyLifeIndex e) -> convertLocalDate(e.getRegisterTime()),
                        Comparator.nullsLast(Comparator.naturalOrder())
                ).reversed());

        List<EsCompanyLifeIndex> sortedList = list.stream()
                .sorted(Optional.ofNullable(fixedComparator)
                        .orElseGet(() ->
                                Comparator.comparing(
                                        EsCompanyLifeIndex::getRegisterTime,
                                        Comparator.nullsLast(Comparator.naturalOrder())
                                )
                        ))
                .collect(Collectors.toList());
        Map<String, Integer> rankMap = new HashMap<>();
        for (int i = 0; i < sortedList.size(); i++) {
            rankMap.put(sortedList.get(i).getName(), i + 1);
        }

        return rankMap;
    }


    /**
     * 动态多字段排序
     *
     * @param list         待排序集合
     * @param primaryField 主排序字段的getter方法
     * @return 排序结果Map（name -> 排名）
     */
    public static <T extends Comparable<? super T>> Map<String, Integer> sortAndRankByCompanyList(
            List<EsCompanyLifeIndex> list,
            Function<EsCompanyLifeIndex, T> primaryField) {

        // 1. 主排序规则（动态字段+空值处理）‌:ml-citation{ref="1,2" data="citationList"}
        Comparator<EsCompanyLifeIndex> primaryComparator = Comparator.comparing(
                primaryField,
                Comparator.nullsLast(Comparator.naturalOrder())
        );

        // 2. 次要排序规则（固定registerTime字段）‌:ml-citation{ref="3,4" data="citationList"}
        Comparator<EsCompanyLifeIndex> secondaryComparator = Comparator.comparing(
                e -> e.getRegisterTime(),
                Comparator.nullsLast(Comparator.naturalOrder())
        );

        // 3. 组合排序规则‌:ml-citation{ref="3,5" data="citationList"}
        List<EsCompanyLifeIndex> sortedList = list.stream()
                .sorted(primaryComparator.thenComparing(secondaryComparator))
                .collect(Collectors.toList());

        // 4. 生成名次Map‌:ml-citation{ref="6" data="citationList"}
        return IntStream.range(0, sortedList.size())
                .boxed()
                .collect(Collectors.toMap(
                        i -> sortedList.get(i).getName(),
                        i -> i + 1,
                        (oldVal, newVal) -> oldVal
                ));
    }


    /**
     * 动态多字段排序
     *
     * @param list         待排序集合
     * @param primaryField 主排序字段的getter方法
     * @return 排序结果Map（name -> 排名）
     */
    public static <T extends Comparable<? super T>> Map<String, Integer> sortAndRankByAppList(
            List<EsAppLifeIndex> list,
            Function<EsAppLifeIndex, T> primaryField) {

        // 1. 主排序规则（动态字段+空值处理）‌:ml-citation{ref="1,2" data="citationList"}
        Comparator<EsAppLifeIndex> primaryComparator = Comparator.comparing(
                primaryField,
                Comparator.nullsLast(Comparator.naturalOrder())
        );

        // 2. 次要排序规则（固定registerTime字段）‌:ml-citation{ref="3,4" data="citationList"}
        Comparator<EsAppLifeIndex> secondaryComparator = Comparator.comparing(
                e -> e.getCreateTime(),
                Comparator.nullsLast(Comparator.naturalOrder())
        );

        // 3. 组合排序规则‌:ml-citation{ref="3,5" data="citationList"}
        List<EsAppLifeIndex> sortedList = list.stream()
                .sorted(primaryComparator.thenComparing(secondaryComparator))
                .collect(Collectors.toList());

        // 4. 生成名次Map‌:ml-citation{ref="6" data="citationList"}
        return IntStream.range(0, sortedList.size())
                .boxed()
                .collect(Collectors.toMap(
                        i -> sortedList.get(i).getName(),
                        i -> i + 1,
                        (oldVal, newVal) -> oldVal
                ));
    }

    /**
     * 应用对象集合动态排序执行器
     *
     * @param list        排序对象集合
     * @param time        时间参数 用于统一维度
     * @param comparators 排序构造器
     * @return java.util.Map<java.lang.String, java.lang.Integer> 排名map
     * @author mxn
     * @date 16:50 2025/2/26
     **/
    @SafeVarargs
    public static Map<String, Integer> dynamicSortByAppList(List<EsAppLifeIndex> list, String time, Comparator<EsAppLifeIndex>... comparators) {
        Comparator<EsAppLifeIndex> fixedComparator = Comparator.comparing((EsAppLifeIndex e) ->
                Period.between(convertLocalDate(e.getCreateTime()),
                        convertLocalDate(time)).getYears()
        ).reversed();

        //动态添加其他排序条件
        for (Comparator<EsAppLifeIndex> comparator : comparators) {
            fixedComparator = fixedComparator.thenComparing(comparator);
        }

        //添加固定的入库时间排序(倒序)
        fixedComparator = fixedComparator.thenComparing(
                Comparator.comparing(
                        (EsAppLifeIndex e) -> convertLocalDate(e.getCreateTime())
                ).reversed()
        );

        List<EsAppLifeIndex> sortedList = list.stream()
                .sorted(fixedComparator != null ?
                        fixedComparator :
                        Comparator.comparing(EsAppLifeIndex::getCreateTime, Comparator.nullsLast(Comparator.naturalOrder()))
                ).collect(Collectors.toList());
        Map<String, Integer> rankMap = new HashMap<>();
        for (int i = 0; i < sortedList.size(); i++) {
            rankMap.put(sortedList.get(i).getName(), i + 1);
        }

        return rankMap;
    }

    /**
     * 安全日期处理工具方法
     *
     * @author mxn
     * @date 21:45 2025/3/2
     **/
    public static String safeDateString(String dateStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
        LocalDateTime date = (dateStr == null || dateStr.isEmpty())
                ? LocalDateTime.now()
                : LocalDateTime.parse(dateStr, formatter);
        return date.format(formatter);
    }

    private static LocalDate convertLocalDate(String time) {
        if (time == null) {
            return LocalDate.MIN;
        }
        try {
            // 解析为OffsetDateTime
            OffsetDateTime utcTime = OffsetDateTime.parse(time, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            return utcTime.toLocalDate();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
