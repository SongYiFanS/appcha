package cn.ijiami.appcha.rest.knowcompany;

import cn.ijiami.appcha.service.knowcompany.KnowCompanyService;
import cn.ijiami.common.vo.knowcompany.*;
import cn.zyn.framework.web.domain.OperateResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


/**
 * @author syf
 * @date 2026-1-29 15:32
 */
@Api(tags = {"1分钟了解企业"})
@RestController
@RequestMapping("/Know/company")
public class KnowCompanyController {

    private static final Logger logger = LoggerFactory.getLogger(KnowCompanyController.class);

    @Autowired
    private KnowCompanyService knowCompanyService;

    @ApiOperation(value = "通过企业id查询应用的板块信息和备案信息", notes = "通过企业id查询应用的板块信息和备案信息")
    @RequestMapping(value = "/getSectionAndRecord/{companyId}", method = RequestMethod.GET)
    @ResponseBody
    public OperateResult<Map<String,Object>> getSectionAndRecord(@PathVariable("companyId") String companyId) {
        OperateResult<Map<String,Object>> operateResult = new OperateResult<>();
        try {
            // 执行查询业务操作
            operateResult.setData(knowCompanyService.getSectionAndRecord(companyId));
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }



    @ApiOperation(value = "查询企业下代表性应用信息", notes = "查询企业下代表性应用信息")
    @RequestMapping(value = "/getRepresentativeApp/{companyId}", method = RequestMethod.GET)
    @ResponseBody
    public OperateResult<RepresentativeAppVo> getRepresentativeApp(@PathVariable("companyId") String companyId) {
        OperateResult<RepresentativeAppVo> operateResult = new OperateResult<>();
        try {
            // 执行查询业务操作
            RepresentativeAppVo representativeApp = knowCompanyService.getRepresentativeApp(companyId);
            operateResult.setData(representativeApp);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }

    @ApiOperation(value = "1分钟了解企业资产总览", notes = "1分钟了解企业资产总览")
    @RequestMapping(value = "/assetOverview/{companyId}", method = RequestMethod.GET)
    @ResponseBody
    public OperateResult<AssetOverviewVo> assetOverview(@PathVariable("companyId") String companyId) {
        OperateResult<AssetOverviewVo> operateResult = new OperateResult<>();
        try {
            // 执行查询业务操作
            AssetOverviewVo assetOverview = knowCompanyService.assetOverview(companyId);
            operateResult.setData(assetOverview);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }

    @ApiOperation(value = "企业数字领域历史沿革", notes = "企业数字领域历史沿革")
    @RequestMapping(value = "/getCompanyDigitalFieldHistory/{companyId}", method = RequestMethod.GET)
    @ResponseBody
    public OperateResult<List<CompanyHistoryNodeVo>> getCompanyDigitalFieldHistory(@PathVariable("companyId") String companyId) {
        OperateResult<List<CompanyHistoryNodeVo>> operateResult = new OperateResult<>();
        try {
            // 执行查询业务操作
            List<CompanyHistoryNodeVo> companyHistoryNodeVoList = knowCompanyService.getCompanyDigitalFieldHistory(companyId);
            operateResult.setData(companyHistoryNodeVoList);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }

    @ApiOperation(value = "数字资产布局", notes = "数字资产布局")
    @RequestMapping(value = "/digitalAssetLayout/{companyId}", method = RequestMethod.GET)
    @ResponseBody
    public OperateResult<List<DigitalAssetLayoutVo>> digitalAssetLayout(@PathVariable("companyId") String companyId) {
        OperateResult<List<DigitalAssetLayoutVo>> operateResult = new OperateResult<>();
        try {
            // 执行查询业务操作
            List<DigitalAssetLayoutVo> digitalAssetLayoutVoList = knowCompanyService.digitalAssetLayout(companyId);
            operateResult.setData(digitalAssetLayoutVoList);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }

    @ApiOperation(value = "AI资产专区", notes = "AI资产专区")
    @RequestMapping(value = "/aiAssets/{companyId}", method = RequestMethod.GET)
    @ResponseBody
    public OperateResult<AIAssetsVo> aiAssets(@PathVariable("companyId") String companyId) {
        OperateResult<AIAssetsVo> operateResult = new OperateResult<>();
        try {
            // 执行查询业务操作
            AIAssetsVo aiAssets = knowCompanyService.aiAssets(companyId);
            operateResult.setData(aiAssets);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }

    @ApiOperation(value = "资产备案", notes = "资产备案")
    @RequestMapping(value = "/assetRegistration/{companyId}", method = RequestMethod.GET)
    @ResponseBody
    public OperateResult<AssetRegistrationVo> assetRegistration(@PathVariable("companyId") String companyId) {
        OperateResult<AssetRegistrationVo> operateResult = new OperateResult<>();
        try {
            // 执行查询业务操作
            AssetRegistrationVo assetRegistrationVo = knowCompanyService.assetRegistration(companyId);
            operateResult.setData(assetRegistrationVo);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }

    @ApiOperation(value = "资产风险", notes = "资产风险")
    @RequestMapping(value = "/assetRisk/{companyId}", method = RequestMethod.GET)
    @ResponseBody
    public OperateResult<AssetRiskVo> assetRisk(@PathVariable("companyId") String companyId) {
        OperateResult<AssetRiskVo> operateResult = new OperateResult<>();
        try {
            // 执行查询业务操作
            AssetRiskVo assetRiskVo = knowCompanyService.assetRisk(companyId);
            operateResult.setData(assetRiskVo);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }

}
