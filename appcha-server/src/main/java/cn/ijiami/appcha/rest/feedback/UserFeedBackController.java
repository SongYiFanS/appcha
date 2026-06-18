package cn.ijiami.appcha.rest.feedback;

import cn.ijiami.appcha.service.IFeedBackService;
import cn.ijiami.common.dto.feedback.UserOpinionAddDto;
import cn.ijiami.common.exception.PhoneCommonException;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 反馈控制器
 */
@Slf4j
@RestController
@RequestMapping("/user/feedback")
public class UserFeedBackController {
    @Resource
    IFeedBackService iFeedBackService;


    @ApiOperation(value = "意见反馈提交", notes = "意见反馈提交")
    @PostMapping("/opinion/add")
    public BaseResponse<Map<String, Object>> addUserOpinion(@RequestBody @Validated UserOpinionAddDto userOpinionAddDto) {
       try {
           iFeedBackService.addUserOpinion(userOpinionAddDto);
           return BaseResponse.OK();
       }catch (PhoneCommonException phoneCommonException){
           return BaseResponse.FAIL(phoneCommonException.getMessage());
       }
    }
}
