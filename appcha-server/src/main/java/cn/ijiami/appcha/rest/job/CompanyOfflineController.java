package cn.ijiami.appcha.rest.job;

import cn.ijiami.appcha.util.ExceptionMessage;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.vo.QueryEnterpriseStatusVo;
import cn.ijiami.common.vo.UserAccountInfoVo;
import cn.ijiami.user.openfeign.UserAccountApiFeign;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.appcha.rest.company.detail.CompanyDetailController;
import cn.ijiami.appcha.service.ICompanyLifeIndexService;
import cn.ijiami.appcha.service.ICompanySearchService;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.enums.CompanyDataAssetStatusEnum;
import cn.ijiami.common.search.CompanyDetail;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.openfeign.IJohCompanyOfflineApiFeign;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

/**
 * 消息controller
 *
 * @author penghairong
 * @data 2023-03-23
 */
@Slf4j
@RestController
@RequestMapping("/company-offline-task")
@Api(value = "/company-offline-task", tags = {"数字资产企业离线任务控制器"})
public class CompanyOfflineController {

    @Autowired
    private IJohCompanyOfflineApiFeign johCompanyOfflineApiFeign;

    @Autowired
    private ICompanySearchService companySearchService;

    @Autowired
    private ICompanyLifeIndexService companyLifeIndexService;

    @Autowired
    private UserAccountApiFeign userAccountApiFeign;

    @ApiOperation(value = "根据companyId判断企业数据是否已计算", notes = "根据companyId判断企业数据是否为存在。true-企业数字资产已计算或企业无数字资产，false-企业有数字资产但未计算并将任务优先级提至最高")
    @GetMapping(value = "/exist/{companyId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Integer> exist(@PathVariable String companyId) throws Exception {
        CompanyDetail companyInfo = companySearchService.findCompanyInfo(companyId);
        if (companyInfo == null) {
            return BaseResponse.FAIL("没有企业信息");
        }
        if (!companyInfo.getAndroid() && !companyInfo.getIos() && !companyInfo.getMini() && !companyInfo.getPub()) {
            //企业没有任何资产
            return BaseResponse.SUCCESS(CompanyDataAssetStatusEnum.NO_DATA_ASSET.getType());
        }

        if (!companyInfo.getAndroid() && !companyInfo.getIos()) {
            //企业下没有安卓ios
            return BaseResponse.SUCCESS(CompanyDataAssetStatusEnum.NO_AZ_IOS.getType());
        }

        CompanyDetailDto companyDetailDto = new CompanyDetailDto();
        companyDetailDto.setCompanyInfoId(companyId);
        // 判断企业应用
        EsCompanyLifeIndex esCompanyLifeIndex = companyLifeIndexService.getSelfCompanyInfo(companyDetailDto);
        // 有数据资产且已经计算
        if (null != esCompanyLifeIndex) {
            try {
            	// 补企业曝光数据
                log.info("补企业曝光数据的企业id {}", companyId);
                johCompanyOfflineApiFeign.exposureQueueJumping(companyId);
                if (StringUtils.isEmpty(esCompanyLifeIndex.getFinishCalculate()) || !esCompanyLifeIndex.getFinishCalculate().equals("1")) {
                    // 说明 还没有计算完,已经在计算中，需要等待计算完成
                }
			} catch (Exception e) {
				log.error("补企业曝光数据任务失败 {}", ExceptionMessage.getStackTrace(e));
			}
            return BaseResponse.SUCCESS(CompanyDataAssetStatusEnum.HAS_COMPUTED_DATA.getType());
        }
        try {
            johCompanyOfflineApiFeign.offlinePriorityTaskByCompanyId(companyId);
        } catch (Exception e) {
            log.error("插队失败 {}", ExceptionMessage.getStackTrace(e));
        }
        return BaseResponse.SUCCESS(CompanyDataAssetStatusEnum.HAS_DIGITAL_ASSET_NO_COMPUTED_DATA.getType());
    }

    @ApiOperation(value = "根据companyId判断企业数据是否已计算", notes = "根据companyId判断企业数据是否为存在。true-企业数字资产已计算或企业无数字资产，false-企业有数字资产但未计算并将任务优先级提至最高")
    @GetMapping(value = "/exist_v2/{companyId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<QueryEnterpriseStatusVo> existV2(@PathVariable String companyId) throws Exception {
        // 获取用户信息
        // 获取上下文用户id
        CompanyDetail companyInfo = companySearchService.findCompanyInfo(companyId);
        if (companyInfo == null) {
            return BaseResponse.FAIL("没有企业信息");
        }
        //todo
        if (!companyInfo.getAndroid() && !companyInfo.getIos()) {
            //企业下没有安卓ios
            return BaseResponse.SUCCESS(QueryEnterpriseStatusVo.builder().computed(true).msg("").build());
        }
        CompanyDetailDto companyDetailDto = new CompanyDetailDto();
        companyDetailDto.setCompanyInfoId(companyId);
        // 判断企业应用
        EsCompanyLifeIndex esCompanyLifeIndex = companyLifeIndexService.getSelfCompanyInfo(companyDetailDto);
        // 有数据资产且已经计算
        if (null != esCompanyLifeIndex) {
            // 补企业曝光数据
            log.info("补企业曝光数据的企业id {}", companyId);
            johCompanyOfflineApiFeign.exposureQueueJumping(companyId);
            if (StringUtils.isEmpty(esCompanyLifeIndex.getFinishCalculate()) || !"1".equals(esCompanyLifeIndex.getFinishCalculate())) {
                // 说明 还没有计算完,已经在计算中，需要等待计算完成
                // 创建一个任务，在计算完成后，发送通知给用户
                try {
                    if(UserContextHolder.getUserId() != null) {
                        BaseResponse<UserAccountInfoVo> baseResponse = userAccountApiFeign.findUserDetail();

                        UserAccountInfoVo userAccountInfoVo = baseResponse.getData();

                        JSONObject notifyMsgToUser = new JSONObject();
                        notifyMsgToUser.put("userId", userAccountInfoVo.getUserId());
                        notifyMsgToUser.put("companyId", companyId);
                        johCompanyOfflineApiFeign.createEnterpriseFinishAfterTask(notifyMsgToUser);
                    }
                } catch (Exception e) {
                    log.info("创建企业完成之后任务失败 企业为 {} 异常为 {}",companyInfo.getName(),ExceptionMessage.getStackTrace(e));
                }
                return BaseResponse.SUCCESS(QueryEnterpriseStatusVo.builder().computed(false).build());
            }
            return BaseResponse.SUCCESS(QueryEnterpriseStatusVo.builder().computed(true).msg("").build());

        }
        // 创建一个任务，在计算完成后，发送通知给用户
        try {
            if(UserContextHolder.getUserId() != null) {
                BaseResponse<UserAccountInfoVo> baseResponse = userAccountApiFeign.findUserDetail();

                UserAccountInfoVo userAccountInfoVo = baseResponse.getData();

                JSONObject notifyMsgToUser = new JSONObject();
                notifyMsgToUser.put("userId", userAccountInfoVo.getUserId());
                notifyMsgToUser.put("companyId", companyId);
                johCompanyOfflineApiFeign.createEnterpriseFinishAfterTask(notifyMsgToUser);
            }
        } catch (Exception e) {
            log.info("创建企业完成之后任务失败 企业为 {} 异常为 {}",companyInfo.getName(),ExceptionMessage.getStackTrace(e));
        }
        return BaseResponse.SUCCESS(QueryEnterpriseStatusVo.builder().computed(false).build());
    }

}
