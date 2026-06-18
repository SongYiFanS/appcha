package cn.ijiami.pay.strategy.handle;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.json.JSONUtil;
import cn.ijiami.common.enums.CallbackStatusCodeEnum;
import cn.ijiami.common.vo.OrderQueryVO;
import cn.ijiami.pay.dto.PayParamDTO;
import cn.ijiami.pay.properties.WxPayProperties;
import cn.ijiami.pay.strategy.AbstractPayWay;
import cn.ijiami.pay.strategy.annotation.Strategy;
import cn.ijiami.pay.strategy.pojo.request.AliPayRequest;
import cn.ijiami.pay.strategy.pojo.result.CallbackSignatureValidResult;
import cn.ijiami.pay.strategy.pojo.result.ClosePayResult;
import cn.ijiami.pay.strategy.pojo.result.OrderQueryResult;
import cn.ijiami.pay.strategy.pojo.result.QrCodePayResult;
import cn.ijiami.pay.util.WxPayUtils;
import com.alibaba.fastjson.JSONObject;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.notification.NotificationConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.app.AppService;
import com.wechat.pay.java.service.payments.jsapi.JsapiService;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.payments.nativepay.NativePayService;
import com.wechat.pay.java.service.payments.nativepay.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.security.PrivateKey;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author cyl
 * @title: WxPayWayAssemble
 * @projectName
 * @description: 微信支付
 * @date 2023年3月22日 11:25:47
 */
@Component
@Strategy("wxpay")
@Slf4j
public class WxPayWay extends AbstractPayWay {

    @Autowired
    Config wxConfig;

    @Autowired
    private WxPayProperties wxPayProperties;


    @Override
    public QrCodePayResult orderQrcodePay(PayParamDTO payParamDTO) throws Exception {
        // request.setXxx(val)设置所需参数，具体参数可见Request定义
        AliPayRequest aliPayRequest = Convert.convert(AliPayRequest.class, payParamDTO.getData());
        PrepayRequest request = new PrepayRequest();
        Amount amount = new Amount();
        amount.setTotal(NumberUtil.mul(aliPayRequest.getRealMoney(), 100).intValue());
        request.setAmount(amount);
        request.setAppid(wxPayProperties.getAppId());
        request.setMchid(wxPayProperties.getMerchantId());
        request.setDescription(aliPayRequest.getGoodsName());
        request.setNotifyUrl(payParamDTO.getPayCallbackUrl());
        request.setOutTradeNo(aliPayRequest.getBizOrderNo());
        request.setAttach(aliPayRequest.getExtendParams());
        // 构建service
        NativePayService wxNativePayService = new NativePayService.Builder().config(wxConfig).build();
        // 调用下单方法，得到应答
        PrepayResponse result = wxNativePayService.prepay(request);
        // 使用微信扫描 code_url 对应的二维码，即可体验Native支付
        QrCodePayResult qrCodePayResult =
            QrCodePayResult.builder().qrCode(result.getCodeUrl()).bizOrderNo(aliPayRequest.getBizOrderNo()).build();
        return qrCodePayResult;
    }

    /**
     * app下单支付
     * @param outTradeNo
     * @param price
     * @param goodsName
     * @return
     */
    public Map<String,String> appOrderPay(String outTradeNo, BigDecimal price, String goodsName) throws Exception{
        Map<String,String> map = new HashMap<>();
        com.wechat.pay.java.service.payments.app.model.PrepayRequest request = new com.wechat.pay.java.service.payments.app.model.PrepayRequest();
        com.wechat.pay.java.service.payments.app.model.Amount amount = new com.wechat.pay.java.service.payments.app.model.Amount();
        amount.setTotal(NumberUtil.mul(price, 100).intValue());
        request.setAmount(amount);
        request.setAppid(wxPayProperties.getAppId1());
        request.setMchid(wxPayProperties.getMerchantId());
        request.setDescription(goodsName);
        request.setNotifyUrl(wxPayProperties.getAppPayCallbackUrl());
        request.setOutTradeNo(outTradeNo);
        AppService appService = new AppService.Builder().config(wxConfig).build();
        com.wechat.pay.java.service.payments.app.model.PrepayResponse response = appService.prepay(request);

        String prepayId = response.getPrepayId();
        // 2. 生成参数
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String nonceStr = WxPayUtils.createNonce(32);
        // 3. 计算签名
        String signStr = wxPayProperties.getAppId1() + "\n" + timestamp + "\n" +
                nonceStr + "\n" + prepayId + "\n";

        PrivateKey privateKey = WxPayUtils.loadPrivateKeyFromPath(wxPayProperties.getPrivateKeyPath());
        String paySign = WxPayUtils.sign(signStr,"SHA256withRSA",privateKey);

        map.put("prepayId",prepayId);
        map.put("timeStamp",timestamp);
        map.put("partnerId",wxPayProperties.getMerchantId());
        map.put("packageValue","Sign=WXPay");
        map.put("nonceStr",nonceStr);
        map.put("signature",paySign);
        map.put("signType","RSA");
        map.put("appId",wxPayProperties.getAppId1());
        return map;
    }


    /**
     * 小程序下单
     * @param outTradeNo
     * @param price
     * @param goodsName
     * @param openid
     * @return
     * @throws Exception
     */
    public Map<String, String> miniProgramOrderPay(String outTradeNo,
                                                   BigDecimal price,
                                                   String goodsName,
                                                   String openid) throws Exception {

        Map<String, String> map = new HashMap<>();

        // 1. 构建请求对象
        com.wechat.pay.java.service.payments.jsapi.model.PrepayRequest request =
                new com.wechat.pay.java.service.payments.jsapi.model.PrepayRequest();

        // 金额
        com.wechat.pay.java.service.payments.jsapi.model.Amount amount =
                new com.wechat.pay.java.service.payments.jsapi.model.Amount();
        amount.setTotal(NumberUtil.mul(price, 100).intValue()); // 单位：分
        request.setAmount(amount);

        // 基本信息
        request.setAppid(wxPayProperties.getMiniAppId()); // 小程序 appid
        request.setMchid(wxPayProperties.getMerchantId());
        request.setDescription(goodsName);
        request.setOutTradeNo(outTradeNo);
        request.setNotifyUrl(wxPayProperties.getMiniPayCallbackUrl());

        // 支付人（小程序必须）
        com.wechat.pay.java.service.payments.jsapi.model.Payer payer =
                new com.wechat.pay.java.service.payments.jsapi.model.Payer();
        payer.setOpenid(openid);
        request.setPayer(payer);

        // 2. 调用下单接口
        JsapiService jsapiService = new JsapiService.Builder()
                .config(wxConfig)
                .build();

        com.wechat.pay.java.service.payments.jsapi.model.PrepayResponse response =
                jsapiService.prepay(request);

        String prepayId = response.getPrepayId();

        // 3. 生成小程序支付参数
        String timeStamp = String.valueOf(Instant.now().getEpochSecond());
        String nonceStr = WxPayUtils.createNonce(32);
        String packageStr = "prepay_id=" + prepayId;

        // 4. 计算签名
        String signStr = wxPayProperties.getMiniAppId() + "\n"
                + timeStamp + "\n"
                + nonceStr + "\n"
                + packageStr + "\n";

        PrivateKey privateKey =
                WxPayUtils.loadPrivateKeyFromPath(wxPayProperties.getPrivateKeyPath());

        String paySign = WxPayUtils.sign(signStr, "SHA256withRSA", privateKey);

        // 5. 返回给小程序前端
        map.put("timeStamp", timeStamp);
        map.put("nonceStr", nonceStr);
        map.put("package", packageStr);
        map.put("signType", "RSA");
        map.put("paySign", paySign);
        map.put("appId",wxPayProperties.getMiniAppId());
        return map;
    }




    @Override
    public OrderQueryResult orderQuery(PayParamDTO payParamDTO) throws Exception {
        AliPayRequest aliPayRequest = Convert.convert(AliPayRequest.class, payParamDTO.getData());
        QueryOrderByOutTradeNoRequest queryRequest = new QueryOrderByOutTradeNoRequest();
        queryRequest.setMchid(wxPayProperties.getMerchantId());
        queryRequest.setOutTradeNo(aliPayRequest.getBizOrderNo());

        NativePayService wxNativePayService = new NativePayService.Builder().config(wxConfig).build();
        Transaction response = wxNativePayService.queryOrderByOutTradeNo(queryRequest);
        OrderQueryResult orderQueryResult = new OrderQueryResult();
        if (response.getTradeState().equals(Transaction.TradeStateEnum.SUCCESS)) {
            //            //已支付
            orderQueryResult.setTradeStatus(true);
            orderQueryResult.setBizOrderNo(response.getOutTradeNo());
            orderQueryResult.setPayTime(new Date());
        } else {
            //查询失败
            orderQueryResult.setTradeStatus(false);
        }
        return orderQueryResult;
    }

    /**
     * app订单查询返回
     * @param outTradeNo
     * @return
     */
    public OrderQueryVO appOrderQuery(String outTradeNo) throws Exception{
        com.wechat.pay.java.service.payments.app.model.QueryOrderByOutTradeNoRequest request = new com.wechat.pay.java.service.payments.app.model.QueryOrderByOutTradeNoRequest();
        request.setMchid(wxPayProperties.getMerchantId());
        request.setOutTradeNo(outTradeNo);
        AppService appService = new AppService.Builder().config(wxConfig).build();
        Transaction response = appService.queryOrderByOutTradeNo(request);

        OrderQueryVO orderQueryVO = new OrderQueryVO();
        if (response.getTradeState().equals(Transaction.TradeStateEnum.SUCCESS)) {
            //            //已支付
            orderQueryVO.setTradeStatus(true);
            orderQueryVO.setBizOrderNo(response.getOutTradeNo());
            orderQueryVO.setPayTime(LocalDateTime.parse(response.getSuccessTime(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        } else {
            //查询失败
            orderQueryVO.setTradeStatus(false);
        }
        return orderQueryVO;
    }



    @Override
    public ClosePayResult orderClosePay(PayParamDTO payParamDTO) {
        AliPayRequest aliPayRequest = Convert.convert(AliPayRequest.class, payParamDTO.getData());
        CloseOrderRequest closeRequest = new CloseOrderRequest();
        closeRequest.setMchid(wxPayProperties.getMerchantId());
        closeRequest.setOutTradeNo(aliPayRequest.getBizOrderNo());
        // 构建service
        NativePayService wxNativePayService = new NativePayService.Builder().config(wxConfig).build();
        wxNativePayService.closeOrder(closeRequest);
        ClosePayResult closeResult = new ClosePayResult();
        closeResult.setBizOrderNo(aliPayRequest.getBizOrderNo());
        closeResult.setClose(true);
        return closeResult;
    }

    @Override
    public <T, E> E orderRefund(PayParamDTO<T> payParamDTO) throws Exception {
        return null;
    }

    @Override
    public <T, E> E orderRefundQuery(PayParamDTO<T> payParamDTO) throws Exception {
        return null;
    }

    @Override
    public CallbackSignatureValidResult callbackValidSignature(PayParamDTO payParamDTO) throws Exception {
        Map<String, String> dataMap = Convert.convert(Map.class, payParamDTO.getData());
        log.info("wx valid signature params==>{}", JSONObject.toJSONString(dataMap));
        // 从请求头中获取信息
        String timestamp = dataMap.get("timestamp");
        String nonce = dataMap.get("nonce");
        String signature = dataMap.get("signature");
        String singType = dataMap.get("singType");
        String serialNumber = dataMap.get("serialNumber");
        String body = dataMap.get("body");
        RequestParam requestParam =
            new RequestParam.Builder().nonce(nonce).serialNumber(serialNumber).signature(signature).signType(singType)
                .timestamp(timestamp).body(body).build();
        // 初始化解析器 NotificationParser
        NotificationParser parser = new NotificationParser((NotificationConfig) wxConfig);
        // 这个Transaction是微信包里面的
        Transaction decryptObject = parser.parse(requestParam, Transaction.class);
        CallbackSignatureValidResult signatureValidResult = new CallbackSignatureValidResult();
        signatureValidResult.setValidFlag(true);
        signatureValidResult.setTradeStatus(true);
        HashMap<String, Object> successMap = new HashMap<>();
        successMap.put("code", CallbackStatusCodeEnum.WX_SUCCESS.getCode());
        successMap.put("message", "成功");
        successMap.put("bizOrderNo",decryptObject.getOutTradeNo());
        HashMap<String, Object> failMap = new HashMap<>();
        failMap.put("code", CallbackStatusCodeEnum.WX_FAIL.getCode());
        failMap.put("message", "失败");
        failMap.put("bizOrderNo",decryptObject.getOutTradeNo());
        signatureValidResult.setCallbackSuccess(JSONUtil.toJsonStr(successMap));
        signatureValidResult.setCallbackFail(JSONUtil.toJsonStr(failMap));

        if (!decryptObject.getTradeState().equals(Transaction.TradeStateEnum.SUCCESS)) {
            signatureValidResult.setValidFlag(false);
            return signatureValidResult;
        }

        signatureValidResult.setBizOrderNo(decryptObject.getOutTradeNo());
        LocalDateTime localDateTime =  ZonedDateTime.parse(decryptObject.getSuccessTime()).toLocalDateTime();
        signatureValidResult.setPayTime(new DateTime(localDateTime));
        signatureValidResult.setOrderNo(decryptObject.getTransactionId());
        signatureValidResult.setChannelBuyerId(decryptObject.getPayer().getOpenid());
        signatureValidResult.setThirdPayNoticeTime(new Date());
        return signatureValidResult;
    }


    /**
     * app支付回调
     * @param payParamDTO
     * @return
     * @throws Exception
     */
    public Map<String,String> appCallbackValidSignature(PayParamDTO payParamDTO) throws Exception{
        Map<String, String> map = new HashMap<>();
        Map<String, String> dataMap = Convert.convert(Map.class, payParamDTO.getData());
        log.info("wx valid signature params==>{}", JSONObject.toJSONString(dataMap));
        // 从请求头中获取信息
        String timestamp = dataMap.get("timestamp");
        String nonce = dataMap.get("nonce");
        String signature = dataMap.get("signature");
        String signType = dataMap.get("singType");
        String serialNumber = dataMap.get("serialNumber");
        String body = dataMap.get("body");
        RequestParam requestParam =
                new RequestParam.Builder().nonce(nonce).serialNumber(serialNumber).signature(signature).signType(signType)
                        .timestamp(timestamp).body(body).build();
        log.info("微信回调参数封装---" + timestamp+ "--" + nonce + "--" + signature + "--" + signType + "--"+ serialNumber + "--" + body);
        // 初始化解析器 NotificationParser
        NotificationParser parser = new NotificationParser((NotificationConfig) wxConfig);
        Transaction decryptObject = parser.parse(requestParam, Transaction.class);
        log.info("微信回调验签完成---");
        map.put("bizOrderNo",decryptObject.getOutTradeNo());
        if (decryptObject.getTradeState().equals(Transaction.TradeStateEnum.SUCCESS)) {
            map.put("code", "success");
            map.put("payCode",decryptObject.getTransactionId());
            map.put("payTime",decryptObject.getSuccessTime());
        }else {
            map.put("code", decryptObject.getTradeState().name());
        }
        return map;
    }

    public static void main(String[] args) {

        String prepayId = "wx1019394299069425b4c722bba620920001";
        // 2. 生成参数
        String timestamp = "1765366783";
        String nonceStr = "Z1GIS3RMTC5HsvnWGuc5dzzVC4DnxYGE";
        // 3. 计算签名
        String signStr = "wx7ca939cd3c314a7c" + "\n" + timestamp + "\n" +
                nonceStr + "\n" + prepayId + "\n";

        PrivateKey privateKey = WxPayUtils.loadPrivateKeyFromPath("F://apiclient_key.pem");
        String paySign = WxPayUtils.sign(signStr,"SHA256withRSA",privateKey);
        System.out.println(paySign);
    }
}
