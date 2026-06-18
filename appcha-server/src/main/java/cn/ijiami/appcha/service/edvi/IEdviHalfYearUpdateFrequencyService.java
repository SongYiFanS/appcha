package cn.ijiami.appcha.service.edvi;

import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.vo.company.detail.CompanyFrequencyLineChartVo;

/**
 * edvi半年更新频率
 *
 * @author moxiaoning
 * @date 2025/2/26
 */
public interface IEdviHalfYearUpdateFrequencyService {
    /**
     * 半年更新频率折线图
     *
     * @param companyDetailDto
     * @return cn.ijiami.common.vo.company.detail.CompanyFrequencyLineChartVo
     * @author mxn
     * @date 15:00 2025/2/27
     **/
    CompanyFrequencyLineChartVo getFrequencyLineChart(CompanyDetailDto companyDetailDto) throws Exception;
}
