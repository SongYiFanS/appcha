package cn.ijiami.appcha.rest.appdetails;

import cn.ijiami.appcha.service.appdetails.AppDetailsService;
import cn.ijiami.common.dto.appdetails.AppChannelDetailDto;
import cn.ijiami.common.dto.appdetails.AppChannelDto;
import cn.ijiami.common.dto.appdetails.EqualCompanyAppDto;
import cn.ijiami.common.vo.appdetails.AppChannelVo;
import cn.ijiami.common.vo.appdetails.EqualCompanyAppVo;
import cn.ijiami.framework.common.exception.IjiamiApplicationException;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.zyn.framework.web.domain.PageListResult;
import cn.zyn.framework.web.domain.PageTable;
import cn.zyn.framework.web.page.PageList;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


/**
 * @author syf
 * @date 2026-3-2 11:56
 */

@Api(tags = {"应用详情基础页"})
@RestController
@RequestMapping("/app/details")
public class AppDetailsController {

    private static final Logger logger = LoggerFactory.getLogger(AppDetailsController.class);

    @Autowired
    private AppDetailsService appDetailsService;

    @ApiOperation(value = "应用商店信息", notes = "应用商店信息")
    @PostMapping("/channelInfo")
    @ResponseBody
    public BaseResponse<Map<String,Object>> channelInfo(@RequestBody AppChannelDto appChannelDto) {
        if(appChannelDto == null || StringUtils.isEmpty(appChannelDto.getAppId())){
            return BaseResponse.ERROR("参数为空");
        }
        try {
            return BaseResponse.SUCCESS(appDetailsService.channelInfo(appChannelDto));
        } catch (IjiamiApplicationException ijm) {
            return BaseResponse.FAIL(ijm.getMessage());
        } catch (Exception e) {
            logger.error("channelInfo error", e);
            return BaseResponse.ERROR();
        }
    }



    @ApiOperation(value = "应用商店信息-首页", notes = "应用商店信息-首页")
    @PostMapping("/channelInfo/home-page")
    @ResponseBody
    public BaseResponse<Map<String,Object>> channelInfoHomePage(@RequestBody AppChannelDto appChannelDto) {
        if(appChannelDto == null || StringUtils.isEmpty(appChannelDto.getAppId())){
            return BaseResponse.ERROR("参数为空");
        }
        try {
            return BaseResponse.SUCCESS(appDetailsService.channelInfoHomePage(appChannelDto));
        } catch (IjiamiApplicationException ijm) {
            return BaseResponse.FAIL(ijm.getMessage());
        } catch (Exception e) {
            logger.error("channelInfo error", e);
            return BaseResponse.ERROR();
        }
    }


    @ApiOperation(value = "应用商店信息-渠道详情", notes = "应用商店信息-渠道详情")
    @PostMapping("/channelInfo/detail")
    public BaseResponse<AppChannelVo> channelInfoDetail(@RequestBody @Validated AppChannelDetailDto appChannelDetailDto) {
        try {
            return BaseResponse.SUCCESS(appDetailsService.channelInfoDetail(appChannelDetailDto));
        } catch (IjiamiApplicationException ijm) {
            return BaseResponse.FAIL(ijm.getMessage());
        } catch (Exception e) {
            logger.error("channelInfo error", e);
            return BaseResponse.ERROR();
        }
    }

    @ApiOperation(value = "同开发者/运营者应用", notes = "同开发者/运营者应用")
    @PostMapping("/equalCompanyApp")
    @ResponseBody
    public PageListResult<EqualCompanyAppVo> equalCompanyApp(@RequestBody EqualCompanyAppDto equalCompanyAppDto) {
        PageList<EqualCompanyAppVo> pageList = new PageList<>();
        PageListResult<EqualCompanyAppVo> result = new PageListResult<>();
        PageTable<EqualCompanyAppVo> pageTable = new PageTable<>();
        if(equalCompanyAppDto == null || StringUtils.isEmpty(equalCompanyAppDto.getAppId()) || StringUtils.isEmpty(equalCompanyAppDto.getType()) ){
            result.setSuccess(false);
            result.setErrorCode("参数为空");
            return result;
        }
        try {
            // 执行查询业务操作
            pageList = appDetailsService.equalCompanyApp(equalCompanyAppDto);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            result.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            result.setSuccess(false);
        }

        pageTable.setPageData(pageList);
        pageTable.setTotalCount(pageList.getTotal());
        result.setData(pageTable);
        return result;
    }

    @ApiOperation(value = "已上架应用商店列表", notes = "已上架应用商店列表")
    @PostMapping("/channelList")
    @ResponseBody
    public PageListResult<AppChannelVo> channelList(@RequestBody AppChannelDto appChannelDto) {
        PageList<AppChannelVo> pageList = new PageList<>();
        PageListResult<AppChannelVo> result = new PageListResult<>();
        PageTable<AppChannelVo> pageTable = new PageTable<>();
        if(appChannelDto == null || StringUtils.isEmpty(appChannelDto.getAppId())){
            result.setSuccess(false);
            result.setErrorCode("参数为空");
            return result;
        }
        try {
            // 执行查询业务操作
            pageList = appDetailsService.channelList(appChannelDto);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            result.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            result.setSuccess(false);
        }
        pageTable.setPageData(pageList);
        pageTable.setTotalCount(pageList.getTotal());
        result.setData(pageTable);
        return result;
    }

}
