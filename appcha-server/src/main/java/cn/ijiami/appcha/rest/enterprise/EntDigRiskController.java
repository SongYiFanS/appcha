package cn.ijiami.appcha.rest.enterprise;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.ijiami.appcha.service.IEntDigRiskService;
import cn.ijiami.appcha.service.INegativeEvaluationService;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.dto.company.detail.DigitalAssetDTO;
import cn.ijiami.common.enums.company.detail.AppTypeEnum;
import cn.ijiami.common.vo.company.detail.CompanyDataVo;
import cn.ijiami.common.vo.company.detail.IndustryAverageDataVO;
import cn.ijiami.common.vo.company.detail.chart.IndustryCategoryVo;
import cn.ijiami.common.vo.company.detail.chart.LineChartDataVo;
import cn.ijiami.common.vo.company.detail.chart.NegativeEvaluationVo;
import cn.ijiami.common.vo.company.detail.chart.VersionSafeRiskVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.zyn.framework.core.exception.ServiceException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;

/**
 * 企业数字风险接口
 * 提供计算企业雷达图指标和企业指标的接口
 * @author liwei
 * @version 1.0
 * @since 2025/02/24
 */
@Api(tags = {"企业数字风险接口"})
@RestController
@RequestMapping("/common/enterprise/risk")
public class EntDigRiskController {


    @Autowired
    private IEntDigRiskService entDigRiskService;


    @Autowired
    private INegativeEvaluationService negativeEvaluationService;

    /**
     * 计算企业指标，包含雷达图数据
     *
     * @param id 企业ID
     * @return 企业指标
     */
    @ApiOperation(value = "企业风险指数图表", notes = "根据企业ID计算企业的安全风险、合规风险、负面评价占比和数字可信度以及企业雷达图指标")
    @GetMapping("/metrics")
    public BaseResponse<Map<String, Object>> calculateMetrics(
            @ApiParam(value = "企业ID", required = true) @RequestParam(value = "id") String id) throws ServiceException, ParseException {
        return BaseResponse.SUCCESS(entDigRiskService.calculateCompanyMetrics(id));
    }

    /**
     * 获取合规风险列表
     *
     * @param digitalAssetDTO 数字资产数据传输对象
     * @return 分页的合规风险列表
     */
    @ApiOperation(value = "获取合规风险列表", notes = "分页获取合规风险列表")
    @PostMapping("/getComplianceRiskList")
    public BaseResponse<Map<String, Object>> getComplianceRiskList(@RequestBody DigitalAssetDTO digitalAssetDTO) throws Exception {
        return BaseResponse.SUCCESS(entDigRiskService.getComplianceRiskList(digitalAssetDTO));
    }


    /**
     * 获取合数字可信度列表
     *
     * @param digitalAssetDTO 数字资产数据传输对象
     * @return 分页的数字可信度列表
     */
    @ApiOperation(value = "获取数字可信度列表", notes = "分页获取数字可信度列表")
    @PostMapping("/getDigitalCredibilityList")
    public BaseResponse<Map<String, Object>> getDigitalCredibilityList(@RequestBody DigitalAssetDTO digitalAssetDTO) throws Exception {
        return BaseResponse.SUCCESS(entDigRiskService.getDigitalCredibilityList(digitalAssetDTO));
    }

    /**
     * 负面评价折线图
     * @param companyDetailDto
     * @return
     * @throws ServiceException
     */
    @ApiOperation(value = "负面评价折线图", notes = "负面评价折线图")
    @PostMapping("/negativeEvaluationLineChart")
    public BaseResponse<Map<String, Object>> getNegativeEvaluationLineChart(
            @RequestBody CompanyDetailDto companyDetailDto) throws ParseException {
        // 创建响应数据的Map
        Map<String, Object> responseMap = new HashMap<>();
        // 添加标签数据
        List<String> labels = negativeEvaluationService.generateLabels();
        responseMap.put("labels", labels);

        /*if (companyDetailDto.getIndustrySecondId() == null) {
            responseMap.put("companyData", Collections.emptyList());
            responseMap.put("industryAverageData", createEmptyData("行业均值"));
            responseMap.put("industryBestData", createEmptyData("行业最优"));
            responseMap.put("industryRanking", null);
            responseMap.put("updateTime", null);
            responseMap.put("rankLevel", null);
            return BaseResponse.SUCCESS(responseMap);
        }*/

        // 获取负面评价数据
        LineChartDataVo data = negativeEvaluationService.getNegativeEvaluationData(companyDetailDto);

        // 转换公司数据
        responseMap.put("companyData", convertCompanyData(data, labels));

        // 转换行业均值数据
        responseMap.put("industryAverageData", convertIndustryData(data != null ? data.getIndustryAverageData() : null, "同类均值", labels));

        // 转换行业最优数据
        responseMap.put("industryBestData", convertIndustryBestData(data != null ? data.getIndustryBestData() : null, "同类最优", labels));

        // 添加行业排名和更新时间
//        responseMap.put("industryRanking", data != null ? data.getIndustryRanking() : "");
        responseMap.put("updateTime", data != null ? data.getUpdateTime() : "");
//        responseMap.put("rankLevel", entDigRiskService.determineRankLevel(data != null ? data.getIndustryRanking() : null));

        // 返回最终响应
        return BaseResponse.SUCCESS(responseMap);
    }

    private Map<String, Object> createEmptyData(String label) {
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("label", label);
        dataMap.put("data", Collections.emptyList());
        return dataMap;
    }

    private List<Map<String, Object>> convertCompanyData(LineChartDataVo data, List<String> desiredOrder) {
        List<Map<String, Object>> companyData = new ArrayList<>();
        if (data != null && data.getCompanyData() != null) {
            for (CompanyDataVo vo : data.getCompanyData()) {
                if (vo != null) {
                    Map<String, Object> companyDataMap = new HashMap<>();
                    companyDataMap.put("label", vo.getLabel());
                    companyDataMap.put("suspectedToBe", vo.getSuspectedToBe());
                    companyDataMap.put("data", reorderData(vo.getData(), desiredOrder));
                    companyData.add(companyDataMap);
                }
            }
        }
        return companyData;
    }

    private Map<String, Object> convertIndustryBestData(IndustryAverageDataVO industryData, String defaultLabel, List<String> desiredOrder) {
        Map<String, Object> industryDataMap = new HashMap<>();
        if (industryData != null) {
            industryDataMap.put("label", industryData.getLabel() != null ? industryData.getLabel() : defaultLabel);
            industryDataMap.put("data", reorderData(industryData.getData(), desiredOrder));
        } else {
            industryDataMap.put("label", defaultLabel);
            industryDataMap.put("data", Collections.emptyList());
        }
        return industryDataMap;
    }

    private Map<String, Object> convertIndustryData(IndustryAverageDataVO industryData, String defaultLabel, List<String> desiredOrder) {
        Map<String, Object> industryDataMap = new HashMap<>();
        if (industryData != null) {
            industryDataMap.put("label", industryData.getLabel() != null ? industryData.getLabel() : defaultLabel);
            industryDataMap.put("data", reorderData(industryData.getData(), desiredOrder));
        } else {
            industryDataMap.put("label", defaultLabel);
            industryDataMap.put("data", Collections.emptyList());
        }
        return industryDataMap;
    }

    // 辅助方法：根据期望顺序重新排序数据
    private List<Double> reorderData(List<Double> data, List<String> desiredOrder) {
        List<Double> reorderedData = new ArrayList<>(Collections.nCopies(desiredOrder.size(), 0.0));
        Map<String, Double> dataMap = new HashMap<>();

        List<String> currentOrder = negativeEvaluationService.generateLabels();
        for (int i = 0; i < currentOrder.size(); i++) {
            dataMap.put(currentOrder.get(i), data.get(i));
        }

        for (int i = 0; i < desiredOrder.size(); i++) {
            reorderedData.set(i, dataMap.getOrDefault(desiredOrder.get(i), 0.0));
        }

        return reorderedData;
    }

    /**
     * 安全风险折线图
     * @param companyDetailDto
     * @return
     * @throws ServiceException
     */
    @ApiOperation(value = "安全风险折线图", notes = "安全风险折线图")
    @PostMapping("/safeRiskLineChart")
    public BaseResponse<Map<String, Object>> getSafeRiskLineChart(
            @RequestBody CompanyDetailDto companyDetailDto) throws ParseException {
        Map<String, Object> responseMap = new HashMap<>();
        // 定义标签
        List<String> labels = Arrays.asList("1", "2", "3", "4", "5", "6");
        responseMap.put("labels", labels);
        /*if (StringUtils.isEmpty(companyDetailDto.getIndustrySecondId())) {
            List<Map<String, Object>> companySafeRiskData = new ArrayList<>();
            Map<String, Object> safeRiskAverageData = new HashMap<>();
            Map<String, Object> safeRiskBestData = new HashMap<>();
            safeRiskAverageData.put("label", "行业均值");
            safeRiskAverageData.put("data", Collections.emptyList());
            responseMap.put("companySafeRiskData", companySafeRiskData);
            responseMap.put("safeRiskAverageData", safeRiskAverageData);
            safeRiskBestData.put("label", "行业最优");
            safeRiskBestData.put("data", Collections.emptyList());
            responseMap.put("safeRiskBestData", safeRiskBestData);
            responseMap.put("safeRiskRanking", null);
            responseMap.put("updateTime", null);
            responseMap.put("rankLevel", null);
            return BaseResponse.SUCCESS(responseMap);
        }*/

        // 获取安全风险折线图数据
        LineChartDataVo data = negativeEvaluationService.getSafeRiskLineData(companyDetailDto);

        // 转换公司数据
        List<Map<String, Object>> companySafeRiskData = new ArrayList<>();
        if (data != null && data.getCompanySafeRiskData() != null) {
        	LinkedHashMap<String, List<Integer>> aggregatedData = new LinkedHashMap<>();
            // 应用名称 -> suspectedToBe 标记
            Map<String, Boolean> suspectedMap = new HashMap<>();
            for (VersionSafeRiskVo vo : data.getCompanySafeRiskData()) {
                if (vo != null) {
                    aggregatedData
                            .computeIfAbsent(vo.getAppName(), k -> new ArrayList<>(Collections.nCopies(labels.size(), 0)))
                            .set(labels.indexOf(String.valueOf(vo.getVersion())), vo.getSafeRiskCount());
                    // suspectedToBe 赋值
                    suspectedMap.put(vo.getAppName(), vo.getSuspectedToBe() != null && vo.getSuspectedToBe());
                }
            }
            for (Map.Entry<String, List<Integer>> entry : aggregatedData.entrySet()) {
                Map<String, Object> companyDataMap = new HashMap<>();
                companyDataMap.put("label", entry.getKey());
                companyDataMap.put("data", entry.getValue());
                companyDataMap.put("suspectedToBe", suspectedMap.getOrDefault(entry.getKey(), false));
                companySafeRiskData.add(companyDataMap);
            }
        }
        responseMap.put("companySafeRiskData", companySafeRiskData);
        if(!StringUtils.isEmpty(companyDetailDto.getIndustrySecondId())){
            // 转换行业均值数据
            Map<String, Object> safeRiskAverageData = new HashMap<>();
            if (data != null && data.getSafeRiskAverageData() != null) {
                safeRiskAverageData.put("data", data.getSafeRiskAverageData().stream().map(VersionSafeRiskVo::getSafeRiskCount).collect(Collectors.toList()));
            }
            safeRiskAverageData.put("label", "同类均值");
            responseMap.put("safeRiskAverageData", safeRiskAverageData);

            // 转换行业最优数据
            Map<String, Object> safeRiskBestData = new HashMap<>();
            if (data != null && data.getSafeRiskBestData() != null) {
                safeRiskBestData.put("data", data.getSafeRiskBestData().stream().map(VersionSafeRiskVo::getSafeRiskCount).collect(Collectors.toList()));
            }
            safeRiskBestData.put("label", "同类最优");
            responseMap.put("safeRiskBestData", safeRiskBestData);

            // 添加行业排名和更新时间
            responseMap.put("safeRiskRanking", data != null ? data.getSafeRiskRanking() : "");

            responseMap.put("rankLevel", entDigRiskService.determineRankLevel(data != null ? data.getSafeRiskRanking() : null));
        }
        responseMap.put("updateTime", data != null ? data.getUpdateTime() : "");
        // 返回最终响应
        return BaseResponse.SUCCESS(responseMap);
    }



    /**
     * 获取公司一级行业分类
     * @param companyId
     * @return
     * @throws ServiceException
     */
    @ApiOperation(value = "获取公司二级行业分类", notes = "根据公司ID获取公司的二级行业分类的ID和名称")
    @GetMapping("/industryCategories")
    public BaseResponse<List<IndustryCategoryVo>> getCompanyIndustryCategories(
            @ApiParam(value = "公司ID", required = true) @RequestParam(value = "companyId") String companyId) throws ServiceException {
        List<IndustryCategoryVo> categories = negativeEvaluationService.getCompanyIndustryCategories(companyId);
        return BaseResponse.SUCCESS(categories);
    }

    /**
     * 应用类型
     * @return
     */
    @ApiOperation(value = "应用类型", notes = "应用类型")
    @GetMapping("/appTypes")
    public BaseResponse<List<AppTypeEnum>> getAppTypes() {
        List<AppTypeEnum> appTypes = Arrays.asList(AppTypeEnum.values());
        return BaseResponse.SUCCESS(appTypes);
    }



    private Map<String, Double> convertListToMap(List<NegativeEvaluationVo> dataList) {
        Map<String, Double> dataMap = new HashMap<>();
        if (dataList != null) {
            for (NegativeEvaluationVo data : dataList) {
                if (data != null && data.getMonth() != null) {
                    dataMap.put(data.getMonth().toString(), data.getNegativeEvaluationRatio());
                }
            }
        }
        return dataMap;
    }

}