package cn.ijiami.appcha.rest.pay;

import cn.ijiami.appcha.service.IPayNotifyService;
import cn.ijiami.framework.common.response.BaseResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * 支付平台回调接口
 *
 * @author wutao
 * @date 2023/5/22 11:58
 */
@RestController
@RequestMapping("/pay")
public class PayNotifyController {
    private static final Logger logger = LoggerFactory.getLogger(PayNotifyController.class);

    @Autowired
    private IPayNotifyService iPayNotifyService;

    /**
     * 微信支付回调
     * @return
     */
    @PostMapping(value = "/wxPayNotify")
    public String wxPayNotify(HttpServletRequest request){
        return iPayNotifyService.wxPayNotify(request);
    }

    /**
     * 支付宝支付回调
     * @return
     */
    @PostMapping(value = "/aliPayNotify")
    public String aliPayNotify(HttpServletRequest request){
        return iPayNotifyService.aliPayNotify(request);
    }


    /**
     * 通联支付回调
     * @param request
     * @param response
     * @return
     */
    @PostMapping(value = "/thirdPartyPay/notify")
    public String thirdPartyPayNotify(HttpServletRequest request, HttpServletResponse response) {
        return iPayNotifyService.thirdPartyPayNotify(request,response);
    }


    /**
     * app支付宝回调
     * @param request
     * @return
     */
    @PostMapping(value = "/appPay/aliPayNotify")
    public String appAliPayNotify(HttpServletRequest request){
        logger.info("开始支付回调");
        return iPayNotifyService.appAliPayNotify(request);
    }

    /**
     * app微信支付回到
     * @param request
     * @return
     */
    @PostMapping(value = "/appPay/wxPayNotify")
    public String appWxPayNotify(HttpServletRequest request){
        return iPayNotifyService.appWxPayNotify(request);
    }

    /**
     * app微信支付回到
     * @param request
     * @return
     */
    @PostMapping(value = "/miniPay/wxPayNotify")
    public String miniWxPayNotify(HttpServletRequest request){
        return iPayNotifyService.appWxPayNotify(request);
    }

    /**
     * 苹果支付回调
     * @return
     *
     */
    @PostMapping(value = "/applePay/notify")
    public BaseResponse<String> handleNotification(@RequestBody Map<String, Object> body){
        return iPayNotifyService.handleNotification(body);
    }

}
