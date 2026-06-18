package cn.ijiami.appcha.service.edvi;

import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.vo.company.detail.edvi.CompanyEdviRadarSetVo;

/**
 * @author moxiaoning
 * @date 2025/2/28
 * @description$
 */
public interface IEdviRadarChartService {

    /**
     * edvi模块 雷达图数据和表格
     *
     * @param companyDetailDto
     * @return cn.ijiami.common.vo.company.detail.edvi.CompanyEdviSetVo
     * @author mxn
     * @date 9:37 2025/2/28
     **/
    CompanyEdviRadarSetVo getEdviAccountInfo(CompanyDetailDto companyDetailDto) throws Exception;
}
