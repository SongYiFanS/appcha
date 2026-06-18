package cn.ijiami.appcha.service.edvi;

import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.vo.company.detail.CompanySurvivalRatePieChartVo;

/**
 * edvi存活率服务
 *
 * @author moxiaoning
 * @date 2025/2/26
 */
public interface IEdviSurvivalRateService {
    /**
     * 获取存活率数据
     *
     * @param companyDetailDto
     * @return cn.ijiami.common.vo.company.detail.CompanySurvivalRatePieChartVo
     * @author mxn
     * @date 9:52 2025/2/28
     **/
    CompanySurvivalRatePieChartVo getSurvivalRatePieChart(CompanyDetailDto companyDetailDto) throws Exception;
}
