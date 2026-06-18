package cn.ijiami.appcha.rest.company.detail;

import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.appcha.service.IAppSearchService;
import cn.ijiami.appcha.service.ICompanyLifeIndexService;
import cn.ijiami.appcha.service.edvi.*;
import cn.ijiami.appcha.util.ExceptionMessage;
import cn.ijiami.common.dto.*;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.dto.influence.EnterpriseExposureDto;
import cn.ijiami.common.dto.influence.InfluenceDto;
import cn.ijiami.common.vo.*;
import cn.ijiami.common.vo.company.detail.CompanyFrequencyLineChartVo;
import cn.ijiami.common.vo.company.detail.CompanyInfoVo;
import cn.ijiami.common.vo.company.detail.CompanySurvivalRatePieChartVo;
import cn.ijiami.common.vo.company.detail.CompanyVariousIndicatorsVo;
import cn.ijiami.common.vo.company.detail.assetslife.CompanyAssetsLifeResultVo;
import cn.ijiami.common.vo.company.detail.edvi.CompanyEdviRadarSetVo;
import cn.ijiami.common.vo.influence.InfluenceInfoVo;
import cn.ijiami.framework.common.exception.IjiamiApplicationException;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author moxiaoning
 * @date 2025/2/24
 * @description$ 企业详情接口
 */
@Slf4j
@RestController
@RequestMapping("/common/companyDetail")
public class CompanyDetailController {

    private static final Logger LOG = LoggerFactory.getLogger(CompanyDetailController.class);

    @Autowired
    private IEdviRadarChartService iEdviRadarChartService;
    @Autowired
    private IEdviAssetsLifeService iEdviAssetsLifeService;
    @Autowired
    private IEdviUpdateIntervalService iEdviUpdateIntervalService;
    @Autowired
    private IEdviDependenceService iEdviDependenceService;
    @Autowired
    private IEdviHalfYearUpdateFrequencyService iEdviHalfYearUpdateFrequencyService;
    @Autowired
    private IEdviSurvivalRateService iEdviSurvivalRateService;

    @Autowired
    private IAppSearchService iAppSearchService;

    @Autowired
    private ICompanyLifeIndexService companyLifeIndexService;


    @ApiOperation(value = "企业生命力指数图表", notes = "企业生命力指数图表")
    @PostMapping(value = "/getEdviAccountInfo")
    public BaseResponse<CompanyEdviRadarSetVo> getEdviAccountInfo(@RequestBody CompanyDetailDto companyDetailDto) {
        try {
            return BaseResponse.SUCCESS(iEdviRadarChartService.getEdviAccountInfo(companyDetailDto));
        } catch (IjiamiApplicationException ijm) {
            return BaseResponse.FAIL(ijm.getMessage());
        } catch (Exception e) {
            LOG.error("获取企业数字生命指数异常", e);
            return BaseResponse.SUCCESS(null);
        }
    }

    @ApiOperation(value = "数字资产寿命", notes = "数字资产寿命")
    @PostMapping(value = "/getAssetsLifeInfo")
    public BaseResponse<CompanyAssetsLifeResultVo> getAssetsLifeInfo(@RequestBody CompanyDetailDto companyDetailDto) {
        try {
            return BaseResponse.SUCCESS(iEdviAssetsLifeService.getAssetsLifeInfo(companyDetailDto));
        } catch (IjiamiApplicationException ijm) {
            return BaseResponse.FAIL(ijm.getMessage());
        } catch (Exception e) {
            LOG.error("获取数字资产寿命异常", e);
            return BaseResponse.SUCCESS(null);
        }
    }

    @ApiOperation(value = "应用更新间隔表", notes = "应用更新间隔表")
    @PostMapping(value = "/getUpdateIntervalInfo")
    public BaseResponse<Map<String, Object>> getUpdateIntervalInfo(@RequestBody CompanyDetailDto companyDetailDto) {
        try {
            return BaseResponse.SUCCESS(iEdviUpdateIntervalService.getUpdateIntervalInfo(companyDetailDto));
        } catch (IjiamiApplicationException ijm) {
            return BaseResponse.FAIL(ijm.getMessage());
        } catch (Exception e) {
            LOG.error("获取数字资产寿命异常", e);
            return BaseResponse.SUCCESS(null);
        }
    }

    @ApiOperation(value = "生态依赖度表格", notes = "生态依赖度表格")
    @PostMapping(value = "/getDependenceInfo")
    public BaseResponse<Map<String, Object>> getDependenceInfo(@RequestBody CompanyDetailDto companyDetailDto) {
        try {
            return BaseResponse.SUCCESS(iEdviDependenceService.getDependenceInfo(companyDetailDto));
        } catch (IjiamiApplicationException ijm) {
            return BaseResponse.FAIL(ijm.getMessage());
        } catch (Exception e) {
            LOG.error("获取生态依赖度数据异常", e);
            return BaseResponse.SUCCESS(null);
        }
    }

    @ApiOperation(value = "半年更新频率", notes = "半年更新频率")
    @PostMapping(value = "/getFrequencyLineChart")
    public BaseResponse<CompanyFrequencyLineChartVo> getFrequencyLineChart(@RequestBody CompanyDetailDto companyDetailDto) {
        try {
            return BaseResponse.SUCCESS(iEdviHalfYearUpdateFrequencyService.getFrequencyLineChart(companyDetailDto));
        } catch (IjiamiApplicationException ijm) {
            return BaseResponse.FAIL(ijm.getMessage());
        } catch (Exception e) {
            LOG.error("获取半年更新频率数据异常", e);
            return BaseResponse.SUCCESS(null);
        }
    }

    @ApiOperation(value = "存活率", notes = "存活率")
    @PostMapping(value = "/getSurvivalRatePieChart")
    public BaseResponse<CompanySurvivalRatePieChartVo> getSurvivalRatePieChart(@RequestBody CompanyDetailDto companyDetailDto) {
        try {
            return BaseResponse.SUCCESS(iEdviSurvivalRateService.getSurvivalRatePieChart(companyDetailDto));
        } catch (IjiamiApplicationException ijm) {
            return BaseResponse.FAIL(ijm.getMessage());
        } catch (Exception e) {
            LOG.error("获取存活率数据异常", e);
            return BaseResponse.SUCCESS(null);
        }
    }

    // 平台渗透率
    @ApiOperation(value = "平台渗透率", notes = "平台渗透率")
    @PostMapping(value = "/platformPenetrateRatio")
    public BaseResponse<PlatformAssetsNumVo> platformPenetrateRatio(@RequestBody PlatformPenetrateRatioDto platformPenetrateRatioDto) {
        try {
            return BaseResponse.SUCCESS(iAppSearchService.platformPenetrateRatio(platformPenetrateRatioDto));
        } catch (Exception e) {
            log.error("platformPenetrateRatio-error {}", ExceptionMessage.getStackTrace(e));
            return BaseResponse.FAIL(e.getMessage());
        }
    }

    // 应用规模维度列表
    @ApiOperation(value = "应用规模维度列表", notes = "应用规模维度列表")
    @PostMapping(value = "/appScaleList")
    public BaseResponse<AssetSizeListVo> appScaleList(@RequestBody AssetSizeListDto assetSizeListDto) {
        try {
            return BaseResponse.SUCCESS(companyLifeIndexService.assetSizeMonth(assetSizeListDto));
        } catch (Exception e) {
            log.error("appScaleList-error {}", ExceptionMessage.getStackTrace(e));
            return BaseResponse.FAIL(e.getMessage());
        }
    }

    /**
     * 渠道覆盖率
     */
    @ApiOperation(value = "渠道覆盖率", notes = "渠道覆盖率")
    @PostMapping(value = "/channelCoverage")
    public BaseResponse<ChannelCoverRateVo> channelCoverage(@RequestBody ChannelCoverRateDto channelCoverageDto) {
        try {
            return BaseResponse.SUCCESS(iAppSearchService.channelCoverRateNew(channelCoverageDto));
        } catch (Exception e) {
            log.error("channelCoverage-error {}", ExceptionMessage.getStackTrace(e));
            return BaseResponse.FAIL(e.getMessage());
        }
    }

    /**
     * 行业多样性  分类多样性
     */
    @ApiOperation(value = "行业多样性", notes = "行业多样性")
    @PostMapping(value = "/industryDiversity")
    public BaseResponse<IndustryDiversityVo> industryDiversity(@RequestBody IndustryDiversityDto industryDiversityDto) {
        try {
            return BaseResponse.SUCCESS(iAppSearchService.industryDiversity(industryDiversityDto));
        } catch (Exception e) {
            log.error("industryDiversity-error {}", ExceptionMessage.getStackTrace(e));
            return BaseResponse.FAIL(e.getMessage());
        }
    }

    /**
     * 企业数字扩张力指数
     */
    @ApiOperation(value = "企业数字扩张力指数图表", notes = "企业数字扩张力指数图表")
    @PostMapping(value = "/tension_index")
    public BaseResponse<TensionIndexsVo> getTensionIndex(@RequestBody TensionIndexDto tensionIndexDto) {
        try {
            return BaseResponse.SUCCESS(companyLifeIndexService.getTensionIndexNew(tensionIndexDto));
        } catch (Exception e) {
            log.error("getTensionIndex-error {}", ExceptionMessage.getStackTrace(e));
            return BaseResponse.FAIL(e.getMessage());
        }
    }

    /**
     * 企业影响力指数
     */
    @ApiOperation(value = "企业影响力指数雷达图", notes = "企业影响力指数雷达图")
    @PostMapping(value = "/enterprise_index")
    public BaseResponse<InfluenceInfoVo> getEnterpriseIndex(@RequestBody InfluenceDto influenceDto) {
        try {
            return BaseResponse.SUCCESS(companyLifeIndexService.getInfluenceIndex(influenceDto));
        } catch (Exception e) {
            log.error("getEnterpriseIndex-error {}", ExceptionMessage.getStackTrace(e));
            return BaseResponse.FAIL(e.getMessage());
        }
    }

    /**
     * 企业曝光指数  改名为 品牌影响力
     */
    @ApiOperation(value = "品牌影响力", notes = "品牌影响力")
    @PostMapping(value = "/enterprise_exposure_index")
    public BaseResponse<EnterpriseExposureVo> getEnterpriseExposureIndex(@RequestBody EnterpriseExposureDto enterpriseExposureDto) {
        try {
            return BaseResponse.SUCCESS(companyLifeIndexService.getEnterpriseExposureIndex(enterpriseExposureDto));
        } catch (Exception e) {
            log.error("getEnterpriseExposureIndex-error {}", ExceptionMessage.getStackTrace(e));
            return BaseResponse.FAIL(e.getMessage());
        }
    }

    /**
     * 企业口碑
     */
    @ApiOperation(value = "企业口碑", notes = "企业口碑")
    @PostMapping(value = "/enterprise_opinions")
    public BaseResponse<EnterpriseExposureVo> getEnterpriseOpinions(@RequestBody EnterpriseExposureDto enterpriseExposureDto) {
        try {
            return BaseResponse.SUCCESS(companyLifeIndexService.getEnterpriseOpinions(enterpriseExposureDto));
        } catch (Exception e) {
            log.error("getEnterpriseOpinions-error {}", ExceptionMessage.getStackTrace(e));
            return BaseResponse.FAIL(e.getMessage());
        }
    }

    /**
     * 品牌曝光 改名为 数字资产影响力
     */
    @ApiOperation(value = "数字资产影响力", notes = "数字资产影响力")
    @PostMapping(value = "/brand_exposure")
    public BaseResponse<BrandExposureVo> getBrandExposure(@RequestBody BrandExposureDto brandExposureDto) {
        try {
            return BaseResponse.SUCCESS(iAppSearchService.brandExposure(brandExposureDto));
        } catch (Exception e) {
            log.error("getBrandExposure-error {}", ExceptionMessage.getStackTrace(e));
            return BaseResponse.FAIL(e.getMessage());
        }
    }

    /**
     * 好感度  改名为用户口碑
     */
    @ApiOperation(value = "用户口碑", notes = "用户口碑")
    @PostMapping(value = "/good_feel")
    public BaseResponse<BrandExposureVo> getUserGoodFeeling(@RequestBody BrandExposureDto brandExposureDto) {
        try {
            return BaseResponse.SUCCESS(iAppSearchService.gracesData(brandExposureDto));
        } catch (Exception e) {
            log.error("getUserGoodFeeling-error {}", ExceptionMessage.getStackTrace(e));
            return BaseResponse.FAIL(e.getMessage());
        }
    }

    /**
     * 企业各项指标雷达图总结
     * @return
     */
    @ApiOperation(value = "企业各项指标雷达图总结", notes = "企业各项指标雷达图总结")
    @PostMapping(value = "/getCompanyVariousIndicators")
    public BaseResponse<CompanyVariousIndicatorsVo> getCompanyVariousIndicators(@RequestBody CompanyDetailDto companyDetailDto){
        try {
            return BaseResponse.SUCCESS(companyLifeIndexService.getCompanyVariousIndicators(companyDetailDto));
        } catch (Exception e) {
            log.error("getUserGoodFeeling-error {}", ExceptionMessage.getStackTrace(e));
            return BaseResponse.FAIL(e.getMessage());
        }
    }

    /**
     * 获取同行的信息
     * @param enterpriseId
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "通过企业id查询所有的行业", notes = "通过企业id查询所有的行业")
    @GetMapping("/get_industry_enterprise_all")
    public BaseResponse<List<CompanyInfoVo>> getIndustryEnterpriseAll(
            @ApiParam(value = "企业ID", required = true) @RequestParam(value = "enterpriseId") String enterpriseId) throws Exception {
        // 查询出所有的企业
        List<EsCompanyLifeIndex> companyLifeIndexList =  companyLifeIndexService.getSameIndustryCompanyList(enterpriseId);
        // companyLifeIndexList 转换成 List<CompanyInfoVo>
        List<CompanyInfoVo> companyInfoVoList = companyLifeIndexList.stream().map(companyLifeIndex -> CompanyInfoVo.builder()
                .companyId(companyLifeIndex.getId())
                .companyName(companyLifeIndex.getName()).build()).collect(Collectors.toList());
        return BaseResponse.SUCCESS(companyInfoVoList);
    }

}
