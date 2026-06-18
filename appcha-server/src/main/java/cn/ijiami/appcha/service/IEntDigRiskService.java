package cn.ijiami.appcha.service;

import cn.ijiami.common.dto.company.detail.DigitalAssetDTO;
import cn.ijiami.common.vo.EntDigRiskRadarChartVo;
import cn.zyn.framework.core.exception.ServiceException;

import java.text.ParseException;
import java.util.Map;

public interface IEntDigRiskService {


    /**
     * 根据企业ID获取雷达图数据
     * @param id
     * @return
     */
    EntDigRiskRadarChartVo calculateRadarValues(String id);


    /**
     * 根据企业ID计算企业指标
     * @param id
     * @return
     * @throws ServiceException
     */
    Map<String, Object> calculateCompanyMetrics(String id) throws ServiceException, ParseException;

    /**
     * 获取合规风险列表
     *
     * @param digitalAssetDTO 数字资产数据传输对象
     * @return 分页的合规风险列表
     */
    Map<String, Object> getComplianceRiskList(DigitalAssetDTO digitalAssetDTO) throws Exception;

    /**
     * 获取数字可信度列表
     *
     * @param digitalAssetDTO 数字资产数据传输对象
     * @return 分页的数字可信度列表
     * @throws ServiceException 如果在获取数字可信度列表时发生错误
     */
    Map<String, Object> getDigitalCredibilityList(DigitalAssetDTO digitalAssetDTO) throws Exception;

    String determineRankLevel(Double aDouble);
}
