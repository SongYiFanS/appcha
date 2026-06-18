package cn.ijiami.job.util;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.ijiami.job.dto.TypeGroup;
import cn.ijiami.job.entity.es.EsAppInfo;

public class BeanGroup {
//	public static void main(String[] args) {
//        // 创建测试数据
//		List<EsAppInfo> beans = new ArrayList<>();
//		EsAppInfo esAppInfo1 = new EsAppInfo();
//		esAppInfo1.setId("1");
//		esAppInfo1.setAppType("1");
//		esAppInfo1.setLatestVersionLastPublishTime("2025-05-15");
//		beans.add(esAppInfo1);
//		
//		EsAppInfo esAppInfo2 = new EsAppInfo();
//		esAppInfo2.setId("2");
//		esAppInfo2.setAppType("2");
//		esAppInfo2.setLatestVersionLastPublishTime("2023-04-10");
//		beans.add(esAppInfo2);
//		
//		EsAppInfo esAppInfo3 = new EsAppInfo();
//		esAppInfo3.setId("3");
//		esAppInfo3.setAppType("1");
//		esAppInfo3.setLatestVersionLastPublishTime("2022-01-01");
//		beans.add(esAppInfo3);
//		
//		EsAppInfo esAppInfo4 = new EsAppInfo();
//		esAppInfo4.setId("4");
//		esAppInfo4.setAppType("1");
//		esAppInfo4.setLatestVersionLastPublishTime("2022-01-01");
//		beans.add(esAppInfo4);
//		
//		EsAppInfo esAppInfo5 = new EsAppInfo();
//		esAppInfo5.setId("5");
//		esAppInfo5.setAppType("1");
//		esAppInfo5.setLatestVersionLastPublishTime("2020-05-20");
//		beans.add(esAppInfo5);
//		
//        // 使用静态方法执行分组
//        GroupingResult result = new GroupingResult(groupBeans(beans));
//        
//        // 打印结果
//        System.out.println("=== 分组结果 ===");
//        printGroupingResult(result);
//        
//        // 演示如何使用其他工具方法
//        System.out.println("=== 工具方法示例 ===");
//        
//        // 获取所有type
//        List<String> allTypes = getAllTypes(result);
//        System.out.println("所有Type: " + allTypes);
//        
//        // 获取特定type的分组
//        TypeGroup typeAGroup = getTypeGroup(result, "A");
//        if (typeAGroup != null) {
//            System.out.println("Type A 近一年IDs: " + typeAGroup.getRecentYearIds());
//            System.out.println("Type A 其他时间IDs: " + typeAGroup.getOtherIds());
//        }
//        
//        // 获取所有近一年的ID
//        List<String> allRecentIds = getAllRecentYearIds(result);
//        System.out.println("所有近一年的IDs: " + allRecentIds);
//        
//        // 获取所有其他时间的ID
//        List<String> allOtherIds = getAllOtherIds(result);
//        System.out.println("所有其他时间的IDs: " + allOtherIds);
//        
//        // 测试空数据
//        System.out.println("=== 空数据测试 ===");
//        GroupingResult emptyResult = new GroupingResult(groupBeans(Collections.emptyList()));
//        printGroupingResult(emptyResult);
//    }
	
	

    
    /**
     * 对Bean列表进行分组处理
     * @param beans Bean列表
     * @return 分组结果
     */
    public static Map<String, TypeGroup> groupBeans(List<EsAppInfo> beans) {
        if (beans == null || beans.isEmpty()) {
            return Collections.emptyMap();
        }
        beans = beans.stream().filter(temp -> StrUtil.isAllNotBlank(temp.getId(),temp.getAppType())).collect(Collectors.toList());
        if (beans == null || beans.isEmpty()) {
            return Collections.emptyMap();
        }
        
        // 计算一年前的日期
        DateTime oneYearAgo = DateUtil.offsetYear(new Date(), -1);
        
        // 按type分组，然后在每个type组内按时间分区
        Map<String, TypeGroup> result = beans.stream()
            .collect(Collectors.groupingBy(
        		EsAppInfo::getAppType,
                Collectors.collectingAndThen(
                    Collectors.partitioningBy(
                        bean -> isWithinRecentYear(bean.getLatestVersionLastPublishTime(), oneYearAgo)
                    ),
                    partition -> createTypeGroup(partition)
                )
            ));
        
//        return new GroupingResult(result);
        
        return result;
    }
    
    /**
     * 判断创建时间是否在近一年内
     * @param createTime 创建时间字符串
     * @param oneYearAgo 一年前的日期
     * @return 是否在近一年内
     */
    private static boolean isWithinRecentYear(String createTime, DateTime oneYearAgo) {
        if (createTime == null || createTime.trim().isEmpty()) {
            return false;
        }
        try {
            return !DateUtil.parse(createTime).isBefore(oneYearAgo);
        } catch (Exception e) {
        	e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 创建类型分组结果
     * @param partition 分区结果
     * @return 类型分组
     */
    private static TypeGroup createTypeGroup(Map<Boolean, List<EsAppInfo>> partition) {
        List<String> recentYearIds = partition.getOrDefault(true, Collections.emptyList())
            .stream()
            .map(EsAppInfo::getId)
            .collect(Collectors.toList());
            
        List<String> otherIds = partition.getOrDefault(false, Collections.emptyList())
            .stream()
            .map(EsAppInfo::getId)
            .collect(Collectors.toList());
            
        return new TypeGroup(recentYearIds, otherIds);
    }
    
    /**
     * 工具方法：打印分组结果
     */
    public static void printGroupingResult(GroupingResult result) {
        if (result == null || result.getTypeGroups() == null) {
            System.out.println("分组结果为空");
            return;
        }
        
        result.getTypeGroups().forEach((type, typeGroup) -> {
            System.out.println("Type: " + type);
            System.out.println("  近一年内的IDs: " + typeGroup.getRecentYearIds());
            System.out.println("  其他时间的IDs: " + typeGroup.getOtherIds());
            System.out.println();
        });
    }
    
    /**
     * 快速获取指定type的分组结果
     * @param result 总分组结果
     * @param type 要查询的type
     * @return 指定type的分组结果，如果不存在返回null
     */
    public static TypeGroup getTypeGroup(GroupingResult result, String type) {
        if (result == null || result.getTypeGroups() == null || type == null) {
            return null;
        }
        return result.getTypeGroups().get(type);
    }
    
    /**
     * 获取所有type列表
     * @param result 分组结果
     * @return 所有type的列表
     */
    public static List<String> getAllTypes(GroupingResult result) {
        if (result == null || result.getTypeGroups() == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(result.getTypeGroups().keySet());
    }
    
    /**
     * 获取所有近一年的ID（跨所有type）
     * @param result 分组结果
     * @return 所有近一年的ID列表
     */
    public static List<String> getAllRecentYearIds(GroupingResult result) {
        if (result == null || result.getTypeGroups() == null) {
            return Collections.emptyList();
        }
        
        return result.getTypeGroups().values().stream()
            .flatMap(typeGroup -> typeGroup.getRecentYearIds().stream())
            .collect(Collectors.toList());
    }
    
    /**
     * 获取所有其他时间的ID（跨所有type）
     * @param result 分组结果
     * @return 所有其他时间的ID列表
     */
    public static List<String> getAllOtherIds(GroupingResult result) {
        if (result == null || result.getTypeGroups() == null) {
            return Collections.emptyList();
        }
        
        return result.getTypeGroups().values().stream()
            .flatMap(typeGroup -> typeGroup.getOtherIds().stream())
            .collect(Collectors.toList());
    }

}


/**
 * 分组结果包装类
 */
class GroupingResult {
    private Map<String, TypeGroup> typeGroups;
    
    public GroupingResult(Map<String, TypeGroup> typeGroups) {
        this.typeGroups = typeGroups;
    }
    
    public Map<String, TypeGroup> getTypeGroups() {
        return typeGroups;
    }
    
    @Override
    public String toString() {
        return "GroupingResult{" + typeGroups + "}";
    }
}

