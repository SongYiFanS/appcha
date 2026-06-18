package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.dingding.DingTalkMessageSender;
import cn.ijiami.appcha.entity.AppleNotificationPayload;
import cn.ijiami.appcha.service.IPayNotifyService;
import cn.ijiami.appcha.util.AppleJwsDecoder;
import cn.ijiami.appcha.util.SybUtil;
import cn.ijiami.common.dto.OrderCallbackDTO;
import cn.ijiami.common.dto.UserVipDTO;
import cn.ijiami.common.enums.CallbackStatusCodeEnum;
import cn.ijiami.common.enums.PaySdkTypeEnum;
import cn.ijiami.common.enums.PayTypeEnum;
import cn.ijiami.common.vo.PayOrderVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.pay.openfeign.IPayOrderApiService;
import cn.ijiami.user.openfeign.IUserVipService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 支付平台回调接口实现类
 *
 * @author wutao
 * @date 2023/5/22 12:14
 */
@Slf4j
@Service
public class PayNotifyServiceImpl implements IPayNotifyService {

    @Autowired
    private IPayOrderApiService payOrderApiService;

    @Autowired
    private IUserVipService userVipService;

    @Value("${pubKey:MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA39xsOViUYTYWsPu3+qTVkSLvVjqLyqZHq4Wl8ZoJnTK2pr5jHpiTbjEPUPvqDmy5hRekteyPI7saMIOdY+Djie0WTYO+3ZJY6xSgCgsiEwCQEhtbOLzb8piVBwotfDQCojuiL6rJSXNzgDhjtdAM8HU5+5C84hawYoFsNt1409mMEn0cb6U5+ih7jSjrhHL0OTqZfiSU1X3fWXjIWb8fpmAlTQjTDoyIITRdrQDmsdi5Ahj9gtzk6l5itFoWUCmiZkZjB5i99MQIvbwleKytbi92k2xpX07xUnGmIKiPsPxHZdAsvdt86zVxrv2mItss2iEcuTL2GpX4ogEWV38y2QIDAQAB}")
    private String pubKey;

    @Value("${signtype:RSA}")
    private String signtype;

    @Autowired
    DingTalkMessageSender dingTalkMessageSender;

    @Override
    public String wxPayNotify(HttpServletRequest request) {
        try {
            Map<String, Object> data = new HashMap<>();
            String timestamp = request.getHeader("Wechatpay-Timestamp");
            data.put("timestamp", timestamp);
            String nonce = request.getHeader("Wechatpay-Nonce");
            data.put("nonce", nonce);
            String signature = request.getHeader("Wechatpay-Signature");
            data.put("signature", signature);
            String singType = request.getHeader("Wechatpay-Signature-Type");
            data.put("singType", singType);
            String serialNumber = request.getHeader("Wechatpay-Serial");
            data.put("serialNumber", serialNumber);
            String body = request.getReader().lines().collect(Collectors.joining());
            data.put("body", body);
            OrderCallbackDTO orderCallbackDTO = OrderCallbackDTO.builder()
                    .payType(PayTypeEnum.WXPAY.getValue())
                    .data(data)
                    .sdkType(PaySdkTypeEnum.OFFICIAL.getValue())
                    .build();
            BaseResponse<Map<String,String>> baseResponse = payOrderApiService.updateCallback(orderCallbackDTO);
            if(baseResponse.getStatus() == 200){
                Map<String,String> map = baseResponse.getData();
                String bizOrderNo = map.get("bizOrderNo");
                BaseResponse<PayOrderVo> orderAddVoBaseResponse = payOrderApiService.getPayResult(bizOrderNo);
                PayOrderVo payOrderVo = orderAddVoBaseResponse.getData();
                if(payOrderVo.getPayStatus() != 1){
                    payOrderVo.setOrderNo(map.get("payCode"));
                    payOrderVo.setPayStatus(1);
                    payOrderVo.setUpdatedTime(LocalDateTime.now());
                    payOrderVo.setPayTime(LocalDateTime.now());
                    payOrderApiService.updateOrderStatus(payOrderVo);
                    Long userId = payOrderVo.getUserId();
                    UserVipDTO userVipDTO = new UserVipDTO();
                    userVipDTO.setVipRulesId(payOrderVo.getGoodsId());
                    userVipDTO.setPayType(2);
                    userVipDTO.setUserId(userId);
                    userVipService.saveUserVip(userVipDTO);
                }
            }
            return "SUCCESS";
        } catch (IOException ex) {
            log.error("微信回调异常", ex);
        }
        return "FAIL";
    }

    @Override
    public String thirdPartyPayNotify(HttpServletRequest request, HttpServletResponse response) {
        try {
            request.setCharacterEncoding("UTF-8");//通知传输的编码为GBK
            response.setCharacterEncoding("UTF-8");
            TreeMap<String, String> params = getParams(request);
            if (SybUtil.validSign(params, pubKey, signtype)) {
                String bizCode = params.get("cusorderid");
                BaseResponse<PayOrderVo> orderAddVoBaseResponse = payOrderApiService.getPayResult(bizCode);
                PayOrderVo payOrderVo = orderAddVoBaseResponse.getData();
                if (params.get("trxstatus").equals("0000")) {
                    String payCode = params.get("chnltrxid");
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
                    LocalDateTime localDateTime = LocalDateTime.parse(params.get("paytime"), formatter);
                    if(payOrderVo != null && payOrderVo.getPayStatus() != 1){
                        payOrderVo.setOrderNo(payCode);
                        payOrderVo.setPayTime(localDateTime);
                        payOrderVo.setUpdatedTime(localDateTime);
                        payOrderVo.setPayStatus(1);
                        payOrderApiService.updateOrderStatus(payOrderVo);
                        Long userId = payOrderVo.getUserId();
                        UserVipDTO userVipDTO = new UserVipDTO();
                        userVipDTO.setVipRulesId(payOrderVo.getGoodsId());
                        userVipDTO.setPayType(payOrderVo.getPayType());
                        userVipDTO.setUserId(userId);
                        userVipService.saveUserVip(userVipDTO);
                        dingTalkMessageSender.sendActionCardMessage("通联"+(payOrderVo.getPayType() == 4 ? "微信" : "支付宝")+"支付", "通联"+(payOrderVo.getPayType() == 4 ? "微信" : "支付宝")+"支付成功的订单号:" + bizCode + ",用户id为:" + payOrderVo.getUserId());
                    }
                } else {
                    if (payOrderVo != null && !params.get("trxstatus").equals("0000")) {
                        payOrderVo.setPayStatus(2);
                        payOrderApiService.updateOrderStatus(payOrderVo);
                        dingTalkMessageSender.sendActionCardMessage("通联"+(payOrderVo.getPayType() == 4 ? "微信" : "支付宝")+"支付", "通联"+(payOrderVo.getPayType() == 4 ? "微信" : "支付宝")+"支付失败的订单号:" + bizCode + ",用户id为:" + payOrderVo.getUserId()+",支付失败返回的状态"+params.get("trxstatus"));
                    }
                }
            } else {
                throw new Exception("验签失败");
            }
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "FAIL";
    }


    @Override
    public String appAliPayNotify(HttpServletRequest request) {
        try{
            log.info("开始支付宝支付回调---------");
            Map<String, String> stringStringMap = convertRequestParamsToMap(request);
            OrderCallbackDTO orderCallbackDTO = OrderCallbackDTO.builder()
                    .payType(PayTypeEnum.APPALIPAY.getValue())
                    .data(stringStringMap)
                    .sdkType(PaySdkTypeEnum.OFFICIAL.getValue())
                    .build();
            BaseResponse<Map<String,String>> baseResponse = payOrderApiService.appPayCallback(orderCallbackDTO);
            log.info("回调状态---------"+baseResponse.getStatus());
            if(baseResponse.getStatus() == 200){
                Map<String,String> map = baseResponse.getData();
                String bizOrderNo = map.get("bizOrderNo");
                log.info("支付订单"+ bizOrderNo +"回调");
                BaseResponse<PayOrderVo> orderAddVoBaseResponse = payOrderApiService.getPayResult(bizOrderNo);
                PayOrderVo payOrderVo = orderAddVoBaseResponse.getData();
                if (payOrderVo != null) {
                    if(map.get("code").equals("success") && payOrderVo.getPayStatus() != 1){
                        payOrderVo.setOrderNo(map.get("payCode"));
                        payOrderVo.setUpdatedTime(LocalDateTime.parse(map.get("payTime"),DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                        payOrderVo.setPayTime(LocalDateTime.parse(map.get("payTime"),DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                        payOrderVo.setPayStatus(1);
                        payOrderApiService.updateOrderStatus(payOrderVo);
                        Long userId = payOrderVo.getUserId();
                        UserVipDTO userVipDTO = new UserVipDTO();
                        userVipDTO.setVipRulesId(payOrderVo.getGoodsId());
                        userVipDTO.setPayType(payOrderVo.getPayType());
                        userVipDTO.setUserId(userId);
                        userVipService.saveUserVip(userVipDTO);
                        dingTalkMessageSender.sendActionCardMessage("官方支付宝支付", "官方支付宝支付成功的订单号:" + bizOrderNo + ",用户id为:" + userId +  ",支付的金额:" + payOrderVo.getRealMoney());
                    }else {
                        if(!map.get("code").equals("success")){
                            payOrderVo.setPayStatus(2);
                            payOrderApiService.updateOrderStatus(payOrderVo);
                            dingTalkMessageSender.sendActionCardMessage("官方支付宝支付", "官方支付宝支付失败的订单号:" + bizOrderNo + ",用户id为:" + payOrderVo.getUserId() +",支付失败返回的状态"+map.get("code")+",支付失败的时间为"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                        }
                    }
                }else {
                    throw new Exception(bizOrderNo +"查询不到订单信息");
                }
                return "SUCCESS";
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return "FAIL";
    }

    @Override
    public String appWxPayNotify(HttpServletRequest request) {
        try {
            log.info("开始微信支付回调---------");
            Map<String, Object> data = new HashMap<>();
            String timestamp = request.getHeader("Wechatpay-Timestamp");
            data.put("timestamp", timestamp);
            String nonce = request.getHeader("Wechatpay-Nonce");
            data.put("nonce", nonce);
            String signature = request.getHeader("Wechatpay-Signature");
            data.put("signature", signature);
            String singType = request.getHeader("Wechatpay-Signature-Type");
            data.put("singType", singType);
            String serialNumber = request.getHeader("Wechatpay-Serial");
            data.put("serialNumber", serialNumber);
            String body = request.getReader().lines().collect(Collectors.joining());
            data.put("body", body);
            OrderCallbackDTO orderCallbackDTO = OrderCallbackDTO.builder()
                    .payType(PayTypeEnum.APPWXPAY.getValue())
                    .data(data)
                    .sdkType(PaySdkTypeEnum.OFFICIAL.getValue())
                    .build();
            BaseResponse<Map<String,String>> baseResponse = payOrderApiService.appPayCallback(orderCallbackDTO);
            if(baseResponse.getStatus() == 200){
                Map<String,String> map = baseResponse.getData();
                String bizOrderNo = map.get("bizOrderNo");
                BaseResponse<PayOrderVo> orderAddVoBaseResponse = payOrderApiService.getPayResult(bizOrderNo);
                PayOrderVo payOrderVo = orderAddVoBaseResponse.getData();
                if (payOrderVo != null) {
                    log.info("查询订单信息---------"+ map.get("code"));
                    if(map.get("code").equals("success") && payOrderVo.getPayStatus() != 1){
                        payOrderVo.setOrderNo(map.get("payCode"));
                        payOrderVo.setUpdatedTime(OffsetDateTime.parse(map.get("payTime")).toLocalDateTime());
                        payOrderVo.setPayTime(OffsetDateTime.parse(map.get("payTime")).toLocalDateTime());
                        payOrderVo.setPayStatus(1);
                        payOrderApiService.updateOrderStatus(payOrderVo);
                        Long userId = payOrderVo.getUserId();
                        UserVipDTO userVipDTO = new UserVipDTO();
                        userVipDTO.setVipRulesId(payOrderVo.getGoodsId());
                        userVipDTO.setPayType(payOrderVo.getPayType());
                        userVipDTO.setUserId(userId);
                        userVipService.saveUserVip(userVipDTO);
                        dingTalkMessageSender.sendActionCardMessage("官方微信支付", "官方微信支付成功的订单号:" + bizOrderNo + ",用户id为:" + userId + ",支付的金额:" + payOrderVo.getRealMoney());
                    }else {
                        if(!map.get("code").equals("success")){
                            payOrderVo.setPayStatus(2);
                            payOrderApiService.updateOrderStatus(payOrderVo);
                            dingTalkMessageSender.sendActionCardMessage("官方微信支付:", "官方微信支付失败的订单号:" + bizOrderNo + ",用户id为:" + payOrderVo.getUserId()+",支付失败返回的状态"+map.get("code")+",支付失败的时间为"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                        }
                    }
                }else {
                    throw new Exception(bizOrderNo +"查询不到订单信息");
                }
                return "SUCCESS";
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return "FAIL";
    }

    @Override
    public BaseResponse<String> handleNotification(Map<String, Object> body) {
        String signedPayload = (String) body.get("signedPayload");
        if (signedPayload == null) {
            return BaseResponse.FAIL("fail");
        }
        try {
            AppleNotificationPayload payload =
                    AppleJwsDecoder.decodeNotification(signedPayload);

            log.info("---" + payload);

            // 核心字段
            String notificationType = payload.getNotificationType();

            log.info("---" + notificationType);
            String subtype = payload.getSubtype();

            if(payload.getData() != null){
                String signedTransactionInfo = payload.getData().getSignedTransactionInfo();

                String[] parts = signedTransactionInfo.split("\\.");
                if (parts.length != 3) {
                    throw new IllegalArgumentException("Invalid JWS format");
                }

                String signJson = new String(
                        java.util.Base64.getUrlDecoder().decode(parts[1])
                );

                JSONObject jsonObject = JSON.parseObject(signJson);


                // 示例：根据类型处理
                handleBusiness(notificationType, subtype, jsonObject);
            }


        }catch (Exception e){
            e.printStackTrace();
            return BaseResponse.FAIL("fail");
        }
        return BaseResponse.SUCCESS("ok");
    }


    private void handleBusiness(String type, String subtype,  JSONObject jsonObject) {
        switch (type) {
            case "DID_RENEW":
                // 订阅续期
                break;
            case "EXPIRED":
                // 订阅到期
                break;
            case "CANCEL":
                // 用户取消
                break;
            case "REFUND":
                // 退款
                // 获取 transactionId
                String transactionId = null;
                if (StringUtils.isNotEmpty(jsonObject.getString("transactionId"))) {
                    transactionId = jsonObject.getString("transactionId");
                    BaseResponse<PayOrderVo> orderAddVoBaseResponse = payOrderApiService.getIosPaySuccessOrder(transactionId);
                    if(orderAddVoBaseResponse.getStatus() == 200) {
                        PayOrderVo payOrderVo = orderAddVoBaseResponse.getData();
                        if(payOrderVo != null){
                            userVipService.updateUserVip(payOrderVo.getUserId());
                        }
                    }
                }
                break;
            default:
                // 其他类型
                break;
        }
    }



    /**
     * 动态遍历获取所有收到的参数,此步非常关键,因为收银宝以后可能会加字段,动态获取可以兼容由于收银宝加字段而引起的签名异常
     * @param request
     * @return
     */
    private TreeMap<String, String> getParams(HttpServletRequest request) throws Exception{
        TreeMap<String, String> map = new TreeMap<String, String>();
        Map reqMap = request.getParameterMap();
        for(Object key:reqMap.keySet()){
            String value = ((String[]) reqMap.get(key))[0];
            if (key.toString().equals("sign")){
                map.put(key.toString(),  value.replaceAll("\\s","+"));
                System.out.println(key + ";" + value.replaceAll("\\s","+"));
            }else {
                map.put(key.toString(), value);
            }
            System.out.println(key + ";" + value);
        }
        return map;
    }

    @Override
    public String aliPayNotify(HttpServletRequest request) {
        try {
            Map<String, String> stringStringMap = convertRequestParamsToMap(request);
            log.info("回调参数--"+ stringStringMap);
            OrderCallbackDTO orderCallbackDTO = OrderCallbackDTO.builder()
                    .payType(PayTypeEnum.ALIPAY.getValue())
                    .data(stringStringMap)
                    .sdkType(PaySdkTypeEnum.OFFICIAL.getValue())
                    .build();
            BaseResponse<Map<String,String>> baseResponse = payOrderApiService.updateCallback(orderCallbackDTO);
            if(baseResponse.getStatus() == 200){
                Map<String,String> map = baseResponse.getData();
                String bizOrderNo = map.get("bizOrderNo");
                BaseResponse<PayOrderVo> orderAddVoBaseResponse = payOrderApiService.getPayResult(bizOrderNo);
                PayOrderVo payOrderVo = orderAddVoBaseResponse.getData();
                if(payOrderVo.getPayStatus() != 1){
                    payOrderVo.setOrderNo(map.get("payCode"));
                    payOrderVo.setPayStatus(1);
                    payOrderVo.setUpdatedTime(LocalDateTime.now());
                    payOrderVo.setPayTime(LocalDateTime.now());
                    payOrderApiService.updateOrderStatus(payOrderVo);
                    Long userId = payOrderVo.getUserId();
                    UserVipDTO userVipDTO = new UserVipDTO();
                    userVipDTO.setVipRulesId(payOrderVo.getGoodsId());
                    userVipDTO.setUserId(userId);
                    userVipDTO.setPayType(1);
                    userVipService.saveUserVip(userVipDTO);
                }
            }
            return "SUCCESS";
        }catch (Exception ex) {
            log.error("支付宝回调异常", ex);
        }
        return "FAIL";
    }


    /**
     * 将request中的参数转换成Map
     * @param request
     * @return
     */
    private Map<String, String> convertRequestParamsToMap(HttpServletRequest request) {
        Map<String, String> retMap = new HashMap<String, String>();

        Set<Map.Entry<String, String[]>> entrySet = request.getParameterMap().entrySet();

        for (Map.Entry<String, String[]> entry : entrySet) {
            String name = entry.getKey();
            String[] values = entry.getValue();
            int valLen = values.length;

            if (valLen == 1) {
                retMap.put(name, values[0]);
            } else if (valLen > 1) {
                StringBuilder sb = new StringBuilder();
                for (String val : values) {
                    sb.append(",").append(val);
                }
                retMap.put(name, sb.toString().substring(1));
            } else {
                retMap.put(name, "");
            }
        }

        return retMap;
    }


    public static void main(String[] args) {

    }
}
