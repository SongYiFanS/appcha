package cn.ijiami.pay.strategy.handle;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.ijiami.common.enums.CallbackStatusCodeEnum;
import cn.ijiami.framework.common.exception.IjiamiRuntimeException;
import cn.ijiami.pay.dto.PayParamDTO;
import cn.ijiami.pay.properties.AliPayProperties;
import cn.ijiami.pay.strategy.AbstractPayWay;
import cn.ijiami.pay.strategy.annotation.Strategy;
import cn.ijiami.pay.strategy.pojo.request.AliPayRequest;
import cn.ijiami.pay.strategy.pojo.result.CallbackSignatureValidResult;
import cn.ijiami.pay.strategy.pojo.result.OrderQueryResult;
import cn.ijiami.pay.strategy.pojo.result.QrCodePayResult;
import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradeAppPayModel;
import com.alipay.api.domain.AlipayTradePrecreateModel;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradeAppPayRequest;
import com.alipay.api.request.AlipayTradePrecreateRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import com.alipay.api.response.AlipayTradePrecreateResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;

/**
 * @author cyl
 * @title: AliPayWayAssemble
 * @projectName
 * @description: 阿里支付
 * @date 2023年3月22日 11:25:56
 */
@Component
@Strategy("alipay")
@Slf4j
public class AliPayWay extends AbstractPayWay {

    private static final String TRADE_SUCCESS = "TRADE_SUCCESS";

    @Autowired
    private AliPayProperties aliPayProperties;

    @Autowired
    AlipayClient aliPayApiClient;

    @Autowired
    AlipayClient aliPayAppApiClient;

    /**
     * 二维码支付下单
     * @param payParamDTO
     * @return
     * @throws Exception
     */
    @Override
    public QrCodePayResult orderQrcodePay(PayParamDTO payParamDTO) throws Exception {
        //实例化客户端
        AliPayRequest aliPayRequest = Convert.convert(AliPayRequest.class, payParamDTO.getData());

        AlipayTradePrecreateRequest request = new AlipayTradePrecreateRequest();
        request.setNotifyUrl(payParamDTO.getPayCallbackUrl());
        AlipayTradePrecreateModel model = new AlipayTradePrecreateModel();
        model.setOutTradeNo(aliPayRequest.getBizOrderNo());
        model.setTotalAmount(aliPayRequest.getRealMoney().toString());
        model.setSubject(aliPayRequest.getGoodsName());
        model.setProductCode("QR_CODE_OFFLINE");
        request.setBizModel(model);

        //发起调用
        try {
            AlipayTradePrecreateResponse response = aliPayApiClient.execute(request,"POST");
            QrCodePayResult qrCodePayResult =
                QrCodePayResult.builder().qrCode(response.getQrCode()).bizOrderNo(response.getOutTradeNo()).build();
            return qrCodePayResult;
        } catch (Exception e) {
            log.error("获取支付二维码报错",e);
            throw new IjiamiRuntimeException(e.getMessage());
        }
    }

    /**
     * app支付下单
     * @param outTradeNo
     * @param price
     * @param goodsName
     * @return
     * @throws Exception
     */
    public String appOrderPay(String outTradeNo, BigDecimal price, String goodsName) throws Exception{
        // 构造请求参数以调用接口
        AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();
        AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
        // 设置商户订单号
        model.setOutTradeNo(outTradeNo);
        model.setTotalAmount(price.toString());
        model.setSubject(goodsName);
        model.setProductCode("QUICK_MSECURITY_PAY");
        request.setBizModel(model);
        request.setNotifyUrl(aliPayProperties.getAppPayCallbackUrl()); // 异步通知地址
        //发起调用
        AlipayTradeAppPayResponse response = aliPayAppApiClient.sdkExecute(request);
        return response.getBody();
    }


    @Override
    public OrderQueryResult orderQuery(PayParamDTO payParamDTO) throws Exception {

        AliPayRequest aliPayRequest = Convert.convert(AliPayRequest.class, payParamDTO.getData());
        // 构造请求参数以调用接口
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        AlipayTradeQueryModel model = new AlipayTradeQueryModel();
        // 设置订单支付时传入的商户订单号
        model.setOutTradeNo(aliPayRequest.getBizOrderNo());
        request.setBizModel(model);

        AlipayTradeQueryResponse response = aliPayApiClient.execute(request);
        OrderQueryResult orderQueryResult = new OrderQueryResult();
        if (TRADE_SUCCESS.equals(response.getTradeStatus())) {
                //已支付
                orderQueryResult.setTradeStatus(true);
                orderQueryResult.setBizOrderNo(response.getOutTradeNo());
                orderQueryResult.setOrderNo(response.getTradeNo());
                orderQueryResult.setPayTime(new Date());
        } else {
            //查询失败
            orderQueryResult.setTradeStatus(false);
        }
        return orderQueryResult;
    }

    @Override
    public <T, E> E orderClosePay(PayParamDTO<T> payParamDTO) throws Exception {
        return null;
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
        //回调参数
        log.info("------开始验签");
        Map<String, String> dataMap = Convert.convert(Map.class, payParamDTO.getData());
        boolean  signVerified = AlipaySignature.rsaCheckV1(dataMap, aliPayProperties.getAlipayPublicKey(), "utf-8", "RSA2");  //调用SDK验证签名
        CallbackSignatureValidResult signatureValidResult = new CallbackSignatureValidResult();
        signatureValidResult.setValidFlag(true);
        signatureValidResult.setTradeStatus(true);
        signatureValidResult.setCallbackSuccess(CallbackStatusCodeEnum.ALI_SUCCESS.getCode());
        signatureValidResult.setCallbackFail(CallbackStatusCodeEnum.ALI_FAIL.getCode());
        if (!signVerified) {
            log.info("1------验签失败");
            signatureValidResult.setValidFlag(false);
            return signatureValidResult;
        }

        if (!TRADE_SUCCESS.equals(dataMap.get("trade_status"))) {
            log.info("2------验签失败");
            signatureValidResult.setTradeStatus(false);
            return signatureValidResult;
        }
        log.info("------验签成功"+dataMap.get("out_trade_no"));
        signatureValidResult.setBizOrderNo(dataMap.get("out_trade_no"));
        signatureValidResult.setPayTime(DateUtil.parseDateTime(dataMap.get("gmt_payment")));
        signatureValidResult.setOrderNo(dataMap.get("trade_no"));
        signatureValidResult.setChannelBuyerId(dataMap.get("buyer_logon_id"));
        signatureValidResult.setThirdPayNoticeTime(DateUtil.parseDateTime(dataMap.get("notify_time")));
        return signatureValidResult;
    }


    /**
     * 支付回调
     * @param payParamDTO
     * @return
     * @throws Exception
     */
    public Map<String,String> appCallbackValidSignature(PayParamDTO payParamDTO) throws Exception{
        Map<String,String> map = new HashMap<>();
        Map<String, String> dataMap = Convert.convert(Map.class, payParamDTO.getData());
        boolean signVerified = AlipaySignature.rsaCheckV1(dataMap, aliPayProperties.getAlipayPublicKey(), "utf-8", "RSA2");  //调用SDK验证签名
        if (!signVerified) {
            throw new Exception("验签失败");
        }
        map.put("bizOrderNo",dataMap.get("out_trade_no"));
        if (TRADE_SUCCESS.equals(dataMap.get("trade_status"))) {
            map.put("code", "success");
            map.put("payCode",dataMap.get("trade_no"));
            map.put("payTime",dataMap.get("gmt_payment"));
        }else {
            map.put("code",dataMap.get("trade_status"));
        }
        return map;
    }
}
