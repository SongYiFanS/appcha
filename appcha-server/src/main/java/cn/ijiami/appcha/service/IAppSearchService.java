package cn.ijiami.appcha.service;

import cn.ijiami.appcha.entity.EsAppInfo;
import cn.ijiami.appcha.entity.armp.category.CategoryNew;
import cn.ijiami.common.dto.*;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.search.AppInfoDetail;
import cn.ijiami.common.search.CompanyDetail;
import cn.ijiami.common.vo.*;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.service.IEsBaseService;
import cn.zyn.framework.web.page.PageArgument;
import cn.zyn.framework.web.page.PageList;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;

import java.util.List;

/**
 * app查询
 */
public interface IAppSearchService extends IEsBaseService<EsAppInfo>{

    /**
     * 分页查询app
     * @return
     * @throws ServiceException
     */
    PageList<AppSearchVo> list(SearchSourceBuilder sourceBuilder, AppSearchDto appSearchDto) throws Exception;


    Long searchCount(SearchSourceBuilder sourceBuilder) throws Exception;

    /**
     * 查询应用基本信息
     * @param id
     * @return
     * @throws Exception
     */
    AppInfoDetail findAppInfo(String id) throws Exception;


    /**
     * 查询应用信息
     * @param id
     * @return
     */
    EsAppInfo findAppBasicInfo(String id);
    List<EsAppInfo> findAppBasicInfoBatch(List<String> ids);

    /**
     * 查询功能类型树
     * @return
     * @throws Exception
     */
    List<CategoryNew> categoryTree() throws Exception;

    /**
     * 企业下的app数
     * @param companyId
     * @return
     * @throws ServiceException
     */
    long countCompanyAppNum(String companyId) throws Exception;

    /**
     * 企业下的类型app数
     * @param companyId
     * @param appType
     * @return
     * @throws Exception
     */
    long countCompanyAppNum(String companyId,String appType) throws Exception;
    
    /**
     * 企业下的类型app数
     * 
     * @param companyDetail
     * @param companyId
     * @throws Exception 
     */
    void countCompanyAppNum(CompanyDetail companyDetail, String companyId) throws Exception;


    /**
     * 分页查询企业下的主要应用
     * @param searchQuery
     * @param pageArgument
     * @return
     * @throws Exception
     */
    PageList<CompanyAppVo> companyAppList(NativeSearchQuery searchQuery, PageArgument pageArgument) throws Exception;


    /**
     * 分页查询负面风险
     * @param companyAppDto
     * @return
     * @throws Exception
     */
    PageList<DownsideRiskVo> companyDownsideRiskList(CompanyAppDto companyAppDto) throws Exception;

    /**
     * 通报分页列表
     * @param companyAppDto
     * @return
     * @throws Exception
     */
    PageList<BulletinAppVo> companyBulletinList(CompanyAppDto companyAppDto) throws Exception;


    /**
     * 分页查询应用运营风险
     * @param companyAppDto
     * @return
     * @throws Exception
     */
    PageList<BusinessRiskVo>  businessRiskList(CompanyAppDto companyAppDto) throws Exception;


    /**
     * 查询应用安全规范
     * @param companyId
     * @return
     * @throws Exception
     */
    AppSafeStandardVo appSafeStandard(String companyId) throws Exception;

//    /**
//     * 企业大事件
//     * @return
//     * @throws Exception
//     */
//    PageList<EsAppPackageVo> companyBigEvent(NativeSearchQuery searchQuery, PageArgument pageArgument) throws Exception;

    /**
     * 企业大事件
     * @return
     * @throws Exception
     */
    List<FirstAppPublishVo> companyBigEvent(String companyId) throws Exception;


    /**
     * 企业应用变更
     * @param companyAppDto
     * @return
     * @throws Exception
     */
    PageList<CompanyAppChangeVo> companyAppChange(CompanyAppDto companyAppDto) throws Exception;

    /**
     * 企业知识产权
     * @param companyAppDto
     * @return
     * @throws Exception
     */
    PageList<CompanyKnowledgeVo> companyKnowledge(CompanyAppDto companyAppDto) throws Exception;

    /**
     * 通过开发者聚合查询app
     * @param name
     * @return
     * @throws Exception
     */
    List<EsAggSearchVo> aggCompanyApp(String name) throws Exception;

    /**
     * 企业成长性
     * @return
     * @throws Exception
     */
    CompanyGrowthVo companyGrowth(CompanyAppDto companyAppDto) throws Exception;

    /**
     * 查询平台渗透率-企业在各个平台的数字资产数
     */
    PlatformAssetsNumVo platformPenetrateRatio(PlatformPenetrateRatioDto platformPenetrateRatioDto) throws Exception;

    /**
     * 渠道覆盖率
     */
    ChannelCoverRateVo channelCoverRateNew(ChannelCoverRateDto channelCoverRateDto) throws Exception;

    /**
     * 行业多样性
     */
    IndustryDiversityVo industryDiversity(IndustryDiversityDto industryDiversityDto) throws Exception;

    /**
     * 品牌曝光
     */
    BrandExposureVo brandExposure(BrandExposureDto brandExposureDto) throws Exception;

    /**
     * 好感度
     */
    BrandExposureVo gracesData(BrandExposureDto brandExposureDto) throws Exception;


    List<CompanyAppsVo> queryCompanyAppList(CompanyAppDto companyAppDto) throws ServiceException;

    /**
     * 根据企业Id和应用类型查询下架的应用
     * @return
     * @throws ServiceException
     */
    List<EsAppInfo> queryOfflineSelfAppList(CompanyDetailDto companyDetailDto) throws Exception;

	/**
	 * 同一个企业下相同应用名称合并，缓存符合条件的安卓/iOS 主键id
	 * 
	 * @param companyId
	 */
	void aggsSameName(String companyId);


    /**
     * 根据企业Id查询应用列表
     * @return
     * @throws ServiceException
     */
    List<EsAppInfo> getAppListByCompanyId(String companyId);

    /**
     * 根据应用ID集合查询应用关注基本信息列表
     * @param appIds
     * @return
     */
    List<EsAppInfo> getAppInfoFlowDetailByAppIds(List<String> appIds);

}
