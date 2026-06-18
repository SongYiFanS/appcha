package cn.ijiami.appcha.service;

import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.common.dto.AssetSizeListDto;
import cn.ijiami.common.dto.TensionIndexDto;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.dto.influence.EnterpriseExposureDto;
import cn.ijiami.common.dto.influence.InfluenceDto;
import cn.ijiami.common.vo.AssetSizeListVo;
import cn.ijiami.common.vo.EnterpriseExposureVo;
import cn.ijiami.common.vo.TensionIndexsVo;
import cn.ijiami.common.vo.company.detail.CompanyVariousIndicatorsVo;
import cn.ijiami.common.vo.influence.InfluenceInfoVo;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.service.IEsBaseService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author moxiaoning
 * @date 2025/2/25
 * @description$
 */
public interface ICompanyLifeIndexService extends IEsBaseService<EsCompanyLifeIndex> {

    /**
     * 获取自身公司信息
     *
     * @param companyDetailDto
     * @return cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex
     * @author mxn
     * @date 17:54 2025/2/27
     **/
    EsCompanyLifeIndex getSelfCompanyInfo(CompanyDetailDto companyDetailDto) throws ServiceException;

    /**
     * 获取同行业同类型应用的企业集合
     *
     * @param companyDetailDto
     * @return java.util.List<cn.ijiami.appcha.entity.statistics.EsAppLifeIndex>
     * @author mxn
     * @date 10:24 2025/2/27
     **/
    List<EsCompanyLifeIndex> getSameIndutrysCompanyList(CompanyDetailDto companyDetailDto) throws ServiceException;

    /**
     * 根据资产寿命计算行业均值
     * @author mxn
     * @date 15:48 2025/3/4
     * @param industrySecondId 行业id
     * @param fieldKey 求均值字段
     * @return int
     **/
    BigDecimal countAvgByField(String industrySecondId,String fieldKey) throws IOException;

    /**
     * 例如求资产寿命排名(主行业)
     * 1、先筛选行业+app类型
     * 2、统计number_assets_lifetime字段比targetValue大的数量
     * 3、+1得到排名
     * @author mxn
     * @date 15:40 2025/3/4
     * @param industrySecondId 行业id
     * @param fieldKey  对比的参数 key
     * @param targetValue   对比值
     * @return int
     **/
    int calculateRank(String industrySecondId,String fieldKey,Double targetValue,String registerKey,String registerTime) throws IOException;

    /**
     * 根据资产寿命计算行业均值
     * @author mxn
     * @date 15:48 2025/3/4
     * @param industryId 行业id
     * @param fieldKey 求均值字段
     * @return int
     **/
    int countAvgByFieldSelectIndustry(String industryId,String fieldKey,String industryGrade) throws IOException;

    /**
     * 应用行业排名
     * 1、先筛选行业+app类型
     * 2、统计number_assets_lifetime字段比targetValue大的数量
     * 3、+1得到排名
     * @author mxn
     * @date 15:40 2025/3/4
     * @param industrySecondId 行业id
     * @param fieldKey  对比的参数 key
     * @param targetValue   对比值
     * @return int
     **/
    int calculateRankByAppIndustry(String industrySecondId,String fieldKey,Double targetValue) throws IOException;

    /**
     * 获取行业总数
     * @author mxn
     * @date 15:40 2025/3/4
     * @return int
     **/
    int calculateTotal(String industrySecondId,String fieldKey) throws IOException;


    /**
     * 获取行业总数
     * @author mxn
     * @date 15:40 2025/3/4
     * @return int
     **/
    int calculateTotalByAppIndustry(String industryId,String fieldKey) throws IOException;

    /**
     * 应用规模维度列表
     */
    AssetSizeListVo assetSizeMonth(AssetSizeListDto assetSizeListDto) throws Exception;

    /**
     * 应用规模维度列表
     */
    AssetSizeListVo assetSizeMonthNew(AssetSizeListDto assetSizeListDto) throws Exception;

    /**
     * 企业数字扩张能力指数
     */
    TensionIndexsVo getTensionIndex(TensionIndexDto tensionIndexDto) throws Exception;


    /**
     * 企业数字扩张力指数
     */
    TensionIndexsVo getTensionIndexNew(TensionIndexDto tensionIndexDto) throws Exception;

     /**
     * 企业影响力指数图表
     */
    InfluenceInfoVo getInfluenceIndex(InfluenceDto influenceDto) throws Exception;

    /**
     * 企业曝光指数
     */
    EnterpriseExposureVo getEnterpriseExposureIndex(EnterpriseExposureDto enterpriseExposureDto) throws Exception;

    /**
     * 企业口碑
     */
    EnterpriseExposureVo getEnterpriseOpinions(EnterpriseExposureDto enterpriseExposureDto) throws Exception;

    /**
     * 企业各项指标雷达图总结
     */
    CompanyVariousIndicatorsVo getCompanyVariousIndicators(CompanyDetailDto companyDetailDto) throws Exception;

    /**
     * 获取本公司所有的同行
     */
    List<EsCompanyLifeIndex> getSameIndustryCompanyList(String companyId) throws Exception;

    EsCompanyLifeIndex querySingeCompanyLifeIndexById(String companyId) throws Exception;
}
