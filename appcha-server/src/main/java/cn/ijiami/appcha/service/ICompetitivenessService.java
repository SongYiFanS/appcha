package cn.ijiami.appcha.service;

import cn.ijiami.common.dto.CompetitivenessDto;
import cn.ijiami.common.vo.company.detail.chart.CompanyCompetitivenessVo;
import cn.ijiami.common.vo.company.detail.chart.CompetitivenessVo;
import cn.ijiami.common.vo.company.detail.chart.InterpretationCompanyCompetitivenessVo;
import cn.zyn.framework.core.exception.ServiceException;

import java.io.IOException;
import java.util.List;

/**
 * @author syf
 * @date 2025-5-16 10:53
 */

public interface ICompetitivenessService {

    /**
     * 查询 企业数字竞争力图表
     * @param competitivenessDto
     * @return
     */
    List<CompanyCompetitivenessVo> companyChart(CompetitivenessDto competitivenessDto) throws IOException;
    InterpretationCompanyCompetitivenessVo interpretationCompanyChart(CompetitivenessDto competitivenessDto) throws IOException;


    /**
     * 查询用户增长速度图表数据
     * @param competitivenessDto
     * @return
     * @throws ServiceException
     */
    List<CompetitivenessVo> userAddSpeedChart(CompetitivenessDto competitivenessDto) throws IOException;

    /**
     * 查询市场份额图表数据
     * @param competitivenessDto
     * @return
     * @throws ServiceException
     */
    List<CompetitivenessVo> marketShareChart(CompetitivenessDto competitivenessDto) throws IOException;

    /**
     * 查询应用数字资产生存力
     * @param competitivenessDto
     * @return
     */
    List<CompetitivenessVo> digitalAssetViability(CompetitivenessDto competitivenessDto) throws IOException;

}
