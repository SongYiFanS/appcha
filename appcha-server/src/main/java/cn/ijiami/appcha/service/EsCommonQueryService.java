package cn.ijiami.appcha.service;

import cn.ijiami.common.vo.influence.MonthAggregationData;
import org.elasticsearch.index.query.BoolQueryBuilder;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*** @ClassName EsCommonAvgService
 * @Description es聚合通用操作
 * @Author dds
 * @Date 2025/6/4 10:30
 */
public interface EsCommonQueryService {
    /**
     * 获取聚合 最大值,平均值-按月维度的取数
     *
     * @param avgField           聚合字段
     * @param nestedAggFieldPath 嵌套字段路径
     * @param nestedAggField     聚合分组字段
     * @param index              索引
     * @param boolQueryBuilder   搜索条件
     * @return 返回聚合的信息
     * @throws IOException 查询es的异常
     */
    List<MonthAggregationData> fetchSafeRiskAverageData(String avgField, String nestedAggFieldPath, String nestedAggField, String index, BoolQueryBuilder boolQueryBuilder) throws IOException;

    /**
     *
     * @param industryId 行业id
     * @param fieldKey 聚合字段
     * @param targetValue 目标值
     * @param registerKey 注册字段
     * @param registerTime 注册时间字段
     * @param industryGradeId 行业等级id
     * @return
     * @throws IOException
     */
    BigDecimal calculateRankSelectIndustry(String industryId, String fieldKey, Object targetValue, String registerKey, String registerTime, String industryGradeId,String index,Boolean greaterThan) throws IOException;

    /**
     * 获取行业均值
     * @param industrySecondId 二级行业名称
     * @param index 索引
     * @param field 基础字段
     * @param scale 保留小数位
     * @return 行业均值
     */
    BigDecimal countIndustryAverage(String industrySecondId,String index, String field,int scale);

    /**
     * 获取app每月指标信息最大值跟均值
     * @param industryId
     * @param appType
     * @param fieldId
     * @param scale
     * @return
     */
    Map<Integer, HashMap<String,Double>> getAppBrandExposureMaxAndAvg(String industryId,String appType,String fieldId,int scale);
}
