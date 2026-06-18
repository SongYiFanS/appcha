package cn.ijiami.appcha.rest.feedback;

import cn.ijiami.appcha.service.IFeedBackService;
import cn.ijiami.common.dto.feedback.ApplicationCorrectRecordAddDto;
import cn.ijiami.common.dto.feedback.ApplicationFeedBackAddDto;
import cn.ijiami.common.dto.feedback.CompanyFeedBackAddDto;
import cn.ijiami.common.exception.PhoneCommonException;
import cn.ijiami.common.vo.feedback.ApplicationChannelVo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 反馈控制器
 */
@Slf4j
@RestController
@RequestMapping("/feedback")
public class FeedBackController {
    @Resource
    IFeedBackService iFeedBackService;


    @ApiOperation(value = "添加企业", notes = "添加企业")
    @PostMapping("/company/add")
    public BaseResponse<Map<String, Object>> companyAdd(@RequestBody @Validated CompanyFeedBackAddDto companyFeedBackAddDto) {
        try {
            iFeedBackService.companyFeedBackAdd(companyFeedBackAddDto);
            return BaseResponse.OK();
        }catch (PhoneCommonException phoneCommonException){
            return BaseResponse.FAIL(phoneCommonException.getMessage());
        }
    }


    @ApiOperation(value = "反馈应用可选渠道列表", notes = "反馈应用可选渠道列表")
    @GetMapping("/application/channel/list")
    public BaseResponse<List<ApplicationChannelVo>> applicationChannelList(@RequestParam(value = "channelType",required = false)Integer channelType) {
        return BaseResponse.SUCCESS(iFeedBackService.applicationChannelList(channelType));
    }

    @ApiOperation(value = "添加应用", notes = "添加应用")
    @PostMapping("/application/add")
    public BaseResponse<Map<String, Object>> applicationAdd(@RequestBody @Validated ApplicationFeedBackAddDto applicationFeedBackAddDto) {
        try {
            iFeedBackService.applicationAdd(applicationFeedBackAddDto);
            return BaseResponse.OK();
        }catch (PhoneCommonException phoneCommonException){
            return BaseResponse.FAIL(phoneCommonException.getMessage());
        }

    }


    @ApiOperation(value = "应用纠错记录", notes = "应用纠错记录")
    @PostMapping("/application/correct/record/add")
    public BaseResponse<Map<String, Object>> addApplicationCorrectRecord(@RequestBody @Validated ApplicationCorrectRecordAddDto applicationCorrectRecordAddDto) {
        iFeedBackService.addApplicationCorrectRecord(applicationCorrectRecordAddDto);
        return BaseResponse.OK();
    }


}
