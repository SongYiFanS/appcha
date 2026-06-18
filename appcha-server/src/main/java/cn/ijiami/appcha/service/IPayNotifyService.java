package cn.ijiami.appcha.service;

import cn.ijiami.framework.common.response.BaseResponse;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * 支付平台回调接口
 *
 * @author wutao
 * @date 2023/5/22 12:05
 */
public interface IPayNotifyService {

    /**
     * 微信支付回调
     * @param request
     * @return
     */
    String wxPayNotify(HttpServletRequest request);

    /**
     * 支付宝支付回调
     * @param request
     * @return
     */
    String aliPayNotify(HttpServletRequest request);

    /**
     * 三方支付回调
     * @param request
     * @param response
     * @return
     */
    String thirdPartyPayNotify(HttpServletRequest request, HttpServletResponse response);


    /**
     * app支付宝支付回调
     * @param request
     * @return
     */
    String appAliPayNotify(HttpServletRequest request);


    /**
     * app微信支付回调
     * @param request
     * @return
     */
    String appWxPayNotify(HttpServletRequest request);


    /**
     * 苹果接口回调
     * @param body
     * @return
     */
    BaseResponse<String> handleNotification(Map<String, Object> body);
}
