package cn.ijiami.pay.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import cn.ijiami.common.enums.NoticeStatusEnum;
import cn.ijiami.common.paysign.PaySignUtil;
import cn.ijiami.pay.entity.PayOrder;
import cn.ijiami.pay.entity.PayServiceApp;
import cn.ijiami.pay.service.IPayOrderService;
import cn.ijiami.pay.service.IPayServiceAppService;
import cn.ijiami.pay.service.NoticeThirdPartyBizLocalService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @author cyl
 * @title: NoticeThirdPartyBizLocalServiceImpl
 * @projectName
 * @description: TODO
 * @date 2023年3月31日 17:05:01
 */
@Slf4j
@Service
public class NoticeThirdPartyBizLocalServiceImpl implements NoticeThirdPartyBizLocalService {

    @Autowired
    private IPayOrderService iPayOrderService;

    @Autowired
    private IPayServiceAppService iPayServiceAppService;

    @Override
    public void updateNoticeThirdParty(PayOrder payOrder) {
        //通知状态
        int noticeStatus = NoticeStatusEnum.SUCCESS.getValue();
        if (StringUtils.isNotBlank(payOrder.getNoticeUrl())) {
                Boolean noticeFlag = commonHttpNoticeBiz(payOrder);
                if (!noticeFlag) {
                    //标记通知失败
                    noticeStatus = NoticeStatusEnum.FAIL.getValue();
                }
        }
        payOrder.setNoticeBizTime(LocalDateTime.now());
        payOrder.setNoticeStatus(noticeStatus);
        payOrder.setNoticeNumber(null == payOrder.getNoticeNumber()? 1:payOrder.getNoticeNumber()+1);
        iPayOrderService.updateById(payOrder);

    }



    /**
    　* @description: 公共通知业务处理
    　* @param ${tags} 
    　* @author cyl
    　* @date 2023年3月31日 17:04:52
    */
    private Boolean commonHttpNoticeBiz(PayOrder payOrder){
        Boolean noticeFlag = false;
        try {
            PayServiceApp serviceApp = iPayServiceAppService.getServiceAppByClientId(payOrder.getClientId());
            Map<String, Object> requestParams = getRequestParams(payOrder);
            //计算签名
            String sign = PaySignUtil.createHexStingSign(requestParams,serviceApp.getPublicKey());
            requestParams.put("sign", sign);
            //通知CP服务器,如果CP返回处理成功
            String bizResponse = HttpUtil.post(payOrder.getNoticeUrl(), JSONUtil.toJsonStr(JSONUtil.parseObj(requestParams, false)),3000);
            log.info("HTTP POST ==> URL:{},bizResponse:{},requestParams:{}", payOrder.getNoticeUrl(), bizResponse, requestParams);
            if ("SUCCESS".equalsIgnoreCase(bizResponse)) {
                noticeFlag = true;
            }
        } catch (Exception e) {
            log.error("notice third party biz fail", e);
        }
        return noticeFlag;
    }

    /**
    　* @description: 获取请求参数
    　* @param ${tags} 
    　* @author cyl
    　* @date 2023年3月31日 17:04:44
    */
    private Map<String, Object> getRequestParams(PayOrder payOrder){
        Map<String, Object> requestParams = new HashMap<>(10);
        //元转化为分
        BigDecimal moneyFen = payOrder.getOrderMoney().multiply(new BigDecimal("100"));
        BigDecimal realMoneyFen =payOrder.getRealMoney().multiply(new BigDecimal("100"));

        //支付状态
        int payStatus = payOrder.getPayStatus();
        //应用ID
        requestParams.put("app", "A001");
        //在客户端由CP应用指定的额外参数，比如可以传游戏中的道具ID、游戏中的用户ID等
        requestParams.put("cbi", payOrder.getExtendParams());
        //支付订单创建时间（毫秒）
        requestParams.put("ct", Timestamp.valueOf(payOrder.getCreatedTime()).getTime());
        //金额（分）
        requestParams.put("fee", moneyFen.intValue());
        //实付金额(分)
        requestParams.put("rfee", realMoneyFen.intValue());
        //付费时间，支付完成时间（毫秒）
        requestParams.put("pt", payOrder.getPayTime()==null ? Timestamp.valueOf(payOrder.getCreatedTime()).getTime() : Timestamp.valueOf(payOrder.getPayTime()).getTime());
        //sdk标识
        requestParams.put("sdk", "0001");
        //业务订单
        requestParams.put("ssid", payOrder.getBizOrderNo());
        //是否成功标志，1标示成功，其余都表示失败
        requestParams.put("st", payStatus);
        //支付订单号
        requestParams.put("tcd", payOrder.getOrderNo());
        //付费用户在渠道平台上的唯一标记
        requestParams.put("uid", payOrder.getUserId());
        //协议版本号，目前为“1”
        requestParams.put("ver", 1);
        //支付方式
        requestParams.put("pty", payOrder.getPayType());

        return requestParams;
    }
}
