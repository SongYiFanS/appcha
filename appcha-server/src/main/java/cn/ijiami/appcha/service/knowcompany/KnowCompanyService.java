package cn.ijiami.appcha.service.knowcompany;

import cn.ijiami.common.vo.CompanyAppsVo;
import cn.ijiami.common.vo.knowcompany.*;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author syf
 * @date 2026-1-29 15:41
 */

public interface KnowCompanyService {

    /**
     * 通过企业id查询应用的板块信息和备案信息
     * @param companyId
     * @return
     */
    Map<String,Object> getSectionAndRecord(String companyId);

    /**
     * 查询企业下代表性应用信息
     * @param companyId
     * @return
     */
    RepresentativeAppVo getRepresentativeApp(String companyId);

    /**
     * 1分钟了解企业资产总览
     * @param companyId
     * @return
     */
    AssetOverviewVo assetOverview(String companyId) throws Exception;

    /**
     * 企业数字领域历史沿革
     * @param companyId
     * @return
     */
    List<CompanyHistoryNodeVo> getCompanyDigitalFieldHistory(String companyId) throws Exception;

    /**
     * 数字资产布局
     * @param companyId
     * @return
     */
    List<DigitalAssetLayoutVo> digitalAssetLayout(String companyId) throws Exception;

    /**
     * AI资产专区
     * @param companyId
     * @return
     */
    AIAssetsVo aiAssets(String companyId);

    /**
     * 资产备案
     * @param companyId
     * @return
     */
    AssetRegistrationVo assetRegistration(String companyId) throws IOException;

    /**
     * 资产风险
     * @param companyId
     * @return
     */
    AssetRiskVo assetRisk(String companyId);
}
