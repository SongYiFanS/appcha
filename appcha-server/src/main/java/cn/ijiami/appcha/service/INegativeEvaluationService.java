package cn.ijiami.appcha.service;

import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.vo.company.detail.chart.IndustryCategoryVo;
import cn.ijiami.common.vo.company.detail.chart.LineChartDataVo;

import java.text.ParseException;
import java.util.List;

public interface INegativeEvaluationService {
    LineChartDataVo getNegativeEvaluationData(CompanyDetailDto companyDetailDto) throws ParseException;

    /**
     * 获取该公司行业一级分类
     * @param companyId
     * @return
     */
    List<IndustryCategoryVo> getCompanyIndustryCategories(String companyId);

    LineChartDataVo getSafeRiskLineData(CompanyDetailDto companyDetailDto) throws ParseException;

    /**
     * 半年月份
     * @return
     */
    List<String> generateLabels();
}
