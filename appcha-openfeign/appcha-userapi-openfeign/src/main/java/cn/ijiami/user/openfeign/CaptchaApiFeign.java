package cn.ijiami.user.openfeign;

import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 拼图验证码接口，不走权限拦截
 * @author wutao
 * @date 2023/4/24 15:52
 */
@RefreshScope
@FeignClient(value = "${ijiami-cloud-user-server-name:APPCHA-USER}")
public interface CaptchaApiFeign {

    String CONTEXT_PATH = "/appcha-user";

    String REQUEST_MAPPING = "/common";

    /**
     * 获取拼图验证码
     * @param data
     * @return ResponseModel
     */
    @PostMapping({CONTEXT_PATH + REQUEST_MAPPING +"/get"})
    ResponseModel get(@RequestBody CaptchaVO data);

    /**
     * 校验拼图验证码
     * @param data
     * @return ResponseModel
     */
    @PostMapping({CONTEXT_PATH + REQUEST_MAPPING +"/check"})
    ResponseModel check(@RequestBody CaptchaVO data);
}
