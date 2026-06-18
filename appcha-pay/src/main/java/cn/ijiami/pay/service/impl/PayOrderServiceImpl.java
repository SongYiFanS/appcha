package cn.ijiami.pay.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.RandomUtil;
import cn.ijiami.common.dto.*;
import cn.ijiami.common.enums.*;
import cn.ijiami.common.vo.*;
import cn.ijiami.framework.common.enums.HiddenEnum;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.framework.kit.utils.NoGenerateUtil;
import cn.ijiami.pay.dto.PayParamDTO;
import cn.ijiami.pay.entity.IosVipRules;
import cn.ijiami.pay.entity.PayOrder;
import cn.ijiami.pay.entity.PayServiceApp;
import cn.ijiami.pay.entity.VipRules;
import cn.ijiami.pay.listener.event.NoticeThirdPartyBizEvent;
import cn.ijiami.pay.mapper.IosVipRulesMapper;
import cn.ijiami.pay.mapper.PayOrderMapper;
import cn.ijiami.pay.mapper.VipRulesMapper;
import cn.ijiami.pay.properties.AliPayProperties;
import cn.ijiami.pay.properties.WxPayProperties;
import cn.ijiami.pay.service.IPayOrderService;
import cn.ijiami.pay.service.IPayServiceAppService;
import cn.ijiami.pay.strategy.PayInvoke;
import cn.ijiami.pay.strategy.enums.PayMethodEnum;
import cn.ijiami.pay.strategy.handle.AliPayWay;
import cn.ijiami.pay.strategy.handle.ApplePayWay;
import cn.ijiami.pay.strategy.handle.WxPayWay;
import cn.ijiami.pay.strategy.pojo.result.ApplePayResponse;
import cn.ijiami.pay.strategy.pojo.result.CallbackSignatureValidResult;
import cn.ijiami.pay.strategy.pojo.result.OrderQueryResult;
import cn.ijiami.pay.strategy.pojo.result.QrCodePayResult;
import cn.ijiami.pay.util.SybConstants;
import cn.ijiami.pay.util.SybUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author cyl
 * @since 2023-03-20
 */
@Service
@Slf4j
public class PayOrderServiceImpl extends ServiceImpl<PayOrderMapper, PayOrder> implements IPayOrderService {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private IPayServiceAppService iPayServiceAppService;

    @Autowired
    private WxPayProperties wxPayProperties;

    @Autowired
    private AliPayProperties aliPayProperties;

    @Autowired
    private SendMqService sendMqService;

    @Autowired
    private VipRulesMapper vipRulesMapper;

    @Autowired
    private IosVipRulesMapper iosVipRulesMapper;

    @Autowired
    private AliPayWay aliPayWay;

    @Autowired
    private WxPayWay wxPayWay;

    @Autowired
    private ApplePayWay applePayWay;

    @Autowired
    private PayOrderMapper payOrderMapper;

    @Value("${notify.url:http://weixin.zywa.com.cn:60008/appcha/pay/thirdPartyPay/notify}")
    private String notifyUrl;
    @Value("${cusid:564584073997VA3}")
    private String cusid;
    @Value("${appid:00345513}")
    private String appid;
    @Value("${prikey:MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQDf3Gw5WJRhNhaw+7f6pNWRIu9WOovKpkerhaXxmgmdMramvmMemJNuMQ9Q++oObLmFF6S17I8juxowg51j4OOJ7RZNg77dkljrFKAKCyITAJASG1s4vNvymJUHCi18NAKiO6IvqslJc3OAOGO10AzwdTn7kLziFrBigWw23XjT2YwSfRxvpTn6KHuNKOuEcvQ5Opl+JJTVfd9ZeMhZvx+mYCVNCNMOjIghNF2tAOax2LkCGP2C3OTqXmK0WhZQKaJmRmMHmL30xAi9vCV4rK1uL3aTbGlfTvFScaYgqI+w/Edl0Cy923zrNXGu/aYi2yzaIRy5MvYalfiiARZXfzLZAgMBAAECggEADmMoQXdD8gt74dwLsvwtDarlHvGcUmXlbUyloaV4wLWlr4nE7Q55Szez+Ex4enzaX4dpepe9i1pXEI8k6mpltVObf1fcSHlDZbhpoLuecQI0QDWp4zegGzNbQJyS18yv7qVOgynCzgmxfqghIGpCqqGeHGDtAsragzo2LkCFp3fRDhBdhjgiwHFT/yQF4/qHhsu2d5EHNNikZv8k4llHCkXqnv6IceCy+9MaVnoSTCdcnx6AuE8QGhbG5Lq7zCoJKuEDJZHxcuUQ5zgU2pDN9CoS126Vy89qJgsklV+FfeKJYJqR8S7OqYmWjWF3Xb52eWz0MaN93iJDVMwKlU0WUQKBgQD7SKLopIeybyR9YzJKkjEBfR5eKbRW+0pDU9UMx5GGlOKa5pHPqWO/0UcIf/Gq4dd5RVw31uifSOQqD/QJtpYNb5itrUyF/us+nkapIjg5dVGb5Y0CrP1d1x5AMt9JdZjv/RFqYEtFSJuZcZLLKVFLdyNz0HP9S7xVqHjsyav4CwKBgQDkEAa3pdFgH43P8Y89/5p42ou+p9uHpTY1NNTZYicxSRsGVWBwCuTmq3RfiLBfLAtppTVd7xEtfg0AwXk5KCxrlBWjcsk9Qgg1j/YWzEPMaDYqVFHVaU+DGrsMbmM8LcWazeJXpy5+mpAdWONlHK3ZIKe95xAzyUAkXnZz3ZY7KwKBgCyiXVWHjBb0yP2AtjkquIu0JsXBEKh2oF1PMcPAWygVoB61n+bMBszWppBq8YlR7k07NcMxaEaK0wRpqwZiqUqfrPYEl1ghzLVltdVrH6ONJD7VynNUOPkHMfdjUeghfFX8lLBZhGU9HW5nDxUJNMh71A9JUqEGZ+CrOTeOJv67AoGBAJGU9WTH8dbFbbY/AexWvNnG0Iv9BPMa8HaYagL2WARrIVgyqeP74FCrRBcz3zpxmDtxHZb/49xBabWAy4xD688kcYer33A+NZVTd4joDaNvJpxwxOhRWFNdfeeak7g3k7uVD5ZafyCMM9C4DDhgTU2cPdfIpxwXrN1Ke5zM53iPAoGBAPhIlqEPViIoIoe7vEkbxqPNwVTasforXda1Oi7drfQ6Fdsi8qcs5zsiHSXg5kIOhCwNlGw506RLoIUmeo7rdO7lHU7qhigl13H85GzhAx2L3KWEkz/tBvLgYPzOdCGrSs9Xotm099w6V6yQviIplRMdEqC15vh5ASxgiPZYStle}")
    private String prikey;
    @Value("${signtype:RSA}")
    private String signtype;

    @Override
    public BaseResponse<OrderAddVo> saveOrder(OrderAddDTO orderAddDTO) {
        PayServiceApp serviceApp = iPayServiceAppService.getServiceAppByClientId(orderAddDTO.getClientId());
        if(null != serviceApp){
            //添加订单信息
            PayOrder order = PayOrder.builder().clientId(orderAddDTO.getClientId())
                .userId(orderAddDTO.getUserId())
                .bizOrderNo(NoGenerateUtil.generateNo("IJM", orderAddDTO.getUserId().toString()))
                .orderMoney(orderAddDTO.getOrderMoney())
                .realMoney(orderAddDTO.getRealMoney())
                .discountRatio(orderAddDTO.getDiscountRatio())
                .goodsName("应用查VIP服务")
                .goodsDesc(orderAddDTO.getGoodsDesc())
                .noticeUrl(serviceApp.getNoticeUrl())
                .noticeStatus(StringUtils.isNotBlank(serviceApp.getNoticeUrl())? NoticeStatusEnum.GETREADY.getValue():NoticeStatusEnum.NOTSTART.getValue())
                .createdTime(LocalDateTime.now())
                .build();
            boolean bool = save(order);
            if(bool){
                //返回订单信息
                OrderAddVo vo = OrderAddVo.builder().bizOrderNo(order.getBizOrderNo())
                    .discountRatio(order.getDiscountRatio()).orderMoney(order.getOrderMoney()).realMoney(order.getRealMoney()).goodsName(order.getGoodsName())
                    .createdTime(order.getCreatedTime()).payee("深圳国华智算科技有限公司").build();
                return BaseResponse.SUCCESS(vo);
            }else{
                return BaseResponse.FAIL("订单添加失败");
            }
        }else{
            return BaseResponse.FAIL("服务ID有误");
        }

    }


    @Override
    public TreeMap<String,String> thirdPartyPay(ThirdPartyPayOrderDTO thirdPartyPayOrderDTO) throws Exception{
        TreeMap<String,String> params = new TreeMap<String,String>();
        params.put("cusid", cusid);
        params.put("appid", appid);
        params.put("version", "12");
        VipRules product = vipRulesMapper.selectById(thirdPartyPayOrderDTO.getProductId());
        if(product == null){
            throw new Exception("未查询到该产品");
        }
        String reqsn = "IJM"+  RandomUtil.randomNumbers(13);
        BigDecimal totalAmount = product.getDiscountAmount() == null ? product.getVipAmount() : product.getDiscountAmount();
        int amount = (int) (totalAmount.doubleValue() * 100);
        params.put("trxamt", String.valueOf(amount));
        params.put("reqsn", reqsn);
        params.put("notify_url",notifyUrl);
        if(thirdPartyPayOrderDTO.getPayType() == 1){
            params.put("paytype", "A02");
        }else {
            params.put("paytype", "W06");
        }
        params.put("randomstr", SybUtil.getValidatecode(8));
        params.put("body", product.getVipName());
        params.put("remark", product.getVipName());
        params.put("validtime", "30");
        params.put("signtype", SybConstants.SIGN_TYPE);
        params.put("isdirectpay","1");
        params.put("sign", SybUtil.unionSign(params,prikey,signtype));
        System.out.println("---"+ new ObjectMapper().writeValueAsString(params));
        PayOrder payOrder = new PayOrder();
        payOrder.setBizOrderNo(reqsn);
        payOrder.setOrderMoney(product.getVipAmount());
        payOrder.setRealMoney(totalAmount);
        payOrder.setPayStatus(0);
        payOrder.setPayType(thirdPartyPayOrderDTO.getPayType() == 1 ? 3 : 4);
        payOrder.setGoodsName("应用查VIP服务");
        payOrder.setCreatedTime(LocalDateTime.now());
        payOrder.setUserId(thirdPartyPayOrderDTO.getUserId());
        payOrderMapper.insert(payOrder);
        return params;
    }

    @Override
    public Object officialPay(ThirdPartyPayOrderDTO thirdPartyPayOrderDTO) throws Exception {
        VipRules product =vipRulesMapper.selectById(thirdPartyPayOrderDTO.getProductId());
        if(product == null){
            throw new Exception("未查询到该产品");
        }
        String outTradeNo = "IJM"+  RandomUtil.randomNumbers(13);
        BigDecimal totalAmount = product.getDiscountAmount() == null ? product.getVipAmount() : product.getDiscountAmount();
        String goodsName = product.getVipName();
        Object result = null;
        if(thirdPartyPayOrderDTO.getPayType() == 1){
            result = aliPayWay.appOrderPay(outTradeNo,totalAmount,goodsName);
        }else {
            result = wxPayWay.appOrderPay(outTradeNo,totalAmount,goodsName);
            System.out.println("---"+ new ObjectMapper().writeValueAsString(result));
        }
        PayOrder payOrder = new PayOrder();
        payOrder.setBizOrderNo(outTradeNo);
        payOrder.setOrderMoney(product.getVipAmount());
        payOrder.setRealMoney(totalAmount);
        payOrder.setPayStatus(0);
        payOrder.setPayType(thirdPartyPayOrderDTO.getPayType() == 1 ? 5 : 6);
        payOrder.setGoodsName("应用查VIP服务");
        payOrder.setCreatedTime(LocalDateTime.now());
        payOrder.setUserId(thirdPartyPayOrderDTO.getUserId());
        payOrderMapper.insert(payOrder);
        return result;
    }


    @Override
    public Object miniPay(MiniPayOrderDTO miniPayOrderDTO) throws Exception {
        VipRules product =vipRulesMapper.selectById(miniPayOrderDTO.getProductId());
        if(product == null){
            throw new Exception("未查询到该产品");
        }
        String outTradeNo = "IJM"+  RandomUtil.randomNumbers(13);
        BigDecimal totalAmount = product.getDiscountAmount() == null ? product.getVipAmount() : product.getDiscountAmount();
        String goodsName = product.getVipName();
        Object result = null;
        if(miniPayOrderDTO.getPayType() == 1){
//            result = aliPayWay.appOrderPay(outTradeNo,totalAmount,goodsName);
        }else {
            result = wxPayWay.miniProgramOrderPay(outTradeNo,totalAmount,goodsName,miniPayOrderDTO.getOpenId());
            System.out.println("---"+ new ObjectMapper().writeValueAsString(result));
        }
        PayOrder payOrder = new PayOrder();
        payOrder.setBizOrderNo(outTradeNo);
        payOrder.setOrderMoney(product.getVipAmount());
        payOrder.setRealMoney(totalAmount);
        payOrder.setPayStatus(0);
        payOrder.setPayType(miniPayOrderDTO.getPayType() == 1 ? 8 : 9);
        payOrder.setGoodsName("应用查VIP服务");
        payOrder.setCreatedTime(LocalDateTime.now());
        payOrder.setUserId(miniPayOrderDTO.getUserId());
        payOrderMapper.insert(payOrder);
        return result;
    }

    @Override
    public BaseResponse<String> applePay(ApplePayDTO applePayDTO) {
        log.info("开始内购验证");
        JSONObject transaction = applePayWay.verifyPayment(applePayDTO.getTransactionId());
        String outTradeNo = "1";
        if(transaction != null){
           outTradeNo = processSuccessPayment(transaction,applePayDTO.getUserId());
            log.info("内购验证完成"+outTradeNo);
           return BaseResponse.SUCCESS(outTradeNo);
        }else {
            return BaseResponse.FAIL(outTradeNo);
        }
    }

    @Override
    public BaseResponse<OrderQrCodeVo> qrCodePay(OrderPayDTO payDTO) {
        LambdaQueryWrapper<PayOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PayOrder::getBizOrderNo,payDTO.getBizOrderNo());
        queryWrapper.eq(PayOrder::getIsShow, HiddenEnum.SHOW.getValue());
        queryWrapper.eq(PayOrder::getPayStatus, PayStatusEnum.LOADING.getValue());
        PayOrder payOrder = getOne(queryWrapper);
        if(null != payOrder){
            OrderQrCodeVo orderQrCodeVo = new OrderQrCodeVo();
            orderQrCodeVo.setBizOrderNo(payDTO.getBizOrderNo());
            if(StringUtils.isBlank(payOrder.getPayQrCode())){
                //调用支付
                PayParamDTO<PayOrder> payParamDTO = new PayParamDTO<>();
                payParamDTO.setPayMethod(PayMethodEnum.ORDER_QRCODE_PAY.getMethod());
                payParamDTO.setSdkType(payOrder.getSdkType());
                payParamDTO.setPayType(payDTO.getPayType());
                payParamDTO.setPaySdkVersion("1.0");
                payParamDTO.setPayCallbackUrl(getPayCallbackUrl(payOrder.getSdkType(), payDTO.getPayType()));
                //设置第三方账单描述
                payParamDTO.setData(payOrder);
                QrCodePayResult payResult = PayInvoke.invoke(payParamDTO);
                //修改数据库qrcode
                PayOrder order = new PayOrder();
                order.setId(payOrder.getId());
                order.setPayType(payDTO.getPayType());
                order.setPayQrCode(payResult.getQrCode());
                order.setUpdatedTime(LocalDateTime.now());
                updateById(order);
                orderQrCodeVo.setQrCode(payResult.getQrCode());
            }else{
                if( Duration.between(payOrder.getUpdatedTime(),LocalDateTime.now()).toMinutes() < 120){
                    orderQrCodeVo.setQrCode(payOrder.getPayQrCode());
                }else{
                    return BaseResponse.FAIL("订单拉起支付超过两小时请重新下单");
                }
            }
            return BaseResponse.SUCCESS(orderQrCodeVo);
        }else{
            return BaseResponse.FAIL("订单查询失败");
        }
    }

    @Override
    public BaseResponse<PayOrderVo> getPayResult(String bizOrderNo) {
        LambdaQueryWrapper<PayOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PayOrder::getBizOrderNo,bizOrderNo);
        queryWrapper.eq(PayOrder::getIsShow, HiddenEnum.SHOW.getValue());
//        queryWrapper.eq(PayOrder::getPayStatus, PayStatusEnum.LOADING.getValue());
        PayOrder payOrder = getOne(queryWrapper);
        if(null != payOrder){
            PayOrderVo vo;
            vo = Convert.convert(PayOrderVo.class,payOrder);
            BigDecimal orderMoney = vo.getOrderMoney();
            QueryWrapper qw = new QueryWrapper();
            qw.eq("vip_amount",orderMoney);
            VipRules vipRules = vipRulesMapper.selectOne(qw);
            vo.setGoodsId(vipRules.getId());
            if(payOrder.getPayStatus().equals(PayStatusEnum.LOADING.getValue())){
                //返回订单信息
                vo.setPayee("深圳国华智算科技有限公司");
                return BaseResponse.SUCCESS(vo);
            }else{
                return BaseResponse.SUCCESS(vo);
            }
        }else{
            return BaseResponse.FAIL("订单查询失败");
        }
    }


    @Override
    public BaseResponse<PayOrderVo> getPaySuccessOrder(String transactionId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("order_no", transactionId);
        queryWrapper.eq("pay_status",1);
        PayOrder payOrder = payOrderMapper.selectOne(queryWrapper);
        if(null != payOrder){
            PayOrderVo vo;
            vo = Convert.convert(PayOrderVo.class,payOrder);
            payOrder.setPayStatus(0);
            payOrderMapper.updateById(payOrder);
            return BaseResponse.SUCCESS(vo);
        }else{
            return BaseResponse.FAIL("订单查询失败");
        }
    }



    @Override
    public BaseResponse<PayOrderVo> getIosPayResult(String bizOrderNo) {
        LambdaQueryWrapper<PayOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PayOrder::getBizOrderNo,bizOrderNo);
        queryWrapper.eq(PayOrder::getIsShow, HiddenEnum.SHOW.getValue());
//        queryWrapper.eq(PayOrder::getPayStatus, PayStatusEnum.LOADING.getValue());
        PayOrder payOrder = getOne(queryWrapper);
        if(null != payOrder){
            PayOrderVo vo;
            vo = Convert.convert(PayOrderVo.class,payOrder);
            BigDecimal orderMoney = vo.getOrderMoney();
            QueryWrapper qw = new QueryWrapper();
            qw.eq("vip_amount",orderMoney);
            IosVipRules vipRules = iosVipRulesMapper.selectOne(qw);
            vo.setIosGoodsId(vipRules.getId());
            if(payOrder.getPayStatus().equals(PayStatusEnum.LOADING.getValue())){
                //返回订单信息
                vo.setPayee("深圳国华智算科技有限公司");
                return BaseResponse.SUCCESS(vo);
            }else{
                return BaseResponse.SUCCESS(vo);
            }
        }else{
            return BaseResponse.FAIL("订单查询失败");
        }
    }


    @Override
    public BaseResponse<Boolean> hiddenOrder(BatchDTO batchDTO) {
        LambdaQueryWrapper<PayOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(PayOrder::getBizOrderNo, batchDTO.getBizNos());
        queryWrapper.eq(PayOrder::getIsShow, HiddenEnum.SHOW.getValue());
        queryWrapper.eq(PayOrder::getUserId, batchDTO.getUserId());
        List<PayOrder> list = list(queryWrapper);
        if(null != list){
            List<PayOrder> updateOrder = list.stream().map(payOrder -> {
                PayOrder order = new PayOrder();
                order.setId(payOrder.getId());
                order.setIsShow(HiddenEnum.HIDDEN.getValue());
                return order;
            }).collect(Collectors.toList());
            boolean bool = updateBatchById(updateOrder);
            return BaseResponse.SUCCESS(bool);
        }else{
            return BaseResponse.FAIL("数据为空");
        }

    }

    @Override
    public BaseResponse<Boolean> updateOrderStatus(PayOrderVo payOrderVo) {
        PayOrder payOrder = Convert.convert(PayOrder.class,payOrderVo);
        boolean bool = updateById(payOrder);
        return BaseResponse.SUCCESS(bool);
    }


    @Override
    public BaseResponse<CommonPageInfo<OrderListVo>> orderPageList(OrderListDTO orderListDTO, Long userId, Integer isShow) {
        LambdaQueryWrapper<PayOrder> queryOrderList = getParam(orderListDTO,userId,isShow);
        PageHelper.startPage(Integer.valueOf(orderListDTO.getPage().toString()), Integer.valueOf(orderListDTO.getRows().toString()));
        List<PayOrder> list = list(queryOrderList);
        PageInfo<PayOrder> pageInfo = new PageInfo<>(list);
        List<OrderListVo> vo = Convert.toList(OrderListVo.class, pageInfo.getList());
        CommonPageInfo<OrderListVo> commonPageInfo = Convert.convert(CommonPageInfo.class, pageInfo);
        commonPageInfo.setList(vo);
        return BaseResponse.SUCCESS(commonPageInfo);
    }


    @Override
    public List<OrderListVo> orderList(Long userId) {
        List<OrderListVo> orderListVOList = new ArrayList<>();
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id",userId);
        queryWrapper.eq("pay_status",1);
        queryWrapper.orderByDesc("created_time");
        List<PayOrder> payOrderList = payOrderMapper.selectList(queryWrapper);
        if(!CollectionUtils.isEmpty(payOrderList)){
            orderListVOList = payOrderList.stream().map(payOrder -> {
                OrderListVo orderListVO = new OrderListVo();
                BeanUtils.copyProperties(payOrder,orderListVO);
                BigDecimal orderMoney = payOrder.getOrderMoney();
                QueryWrapper qw = new QueryWrapper();
                qw.eq("vip_amount",orderMoney);
                if(payOrder.getPayType() == 7){
                    IosVipRules iosVipRules = iosVipRulesMapper.selectOne(qw);
                    orderListVO.setGoodsId(iosVipRules.getId());
                }else {
                    VipRules vipRules = vipRulesMapper.selectOne(qw);
                    orderListVO.setGoodsId(String.valueOf(vipRules.getId()));
                }
                return orderListVO;
            }).collect(Collectors.toList());
        }
        return orderListVOList;
    }

    @Override
    public BaseResponse<List<OrderListVo>> exportOrderList(OrderListDTO orderListDTO,Long userId,Integer isShow) {
        LambdaQueryWrapper<PayOrder> queryOrderList = getParam(orderListDTO,userId,isShow);
        List<PayOrder> list = list(queryOrderList);
        List<OrderListVo> vo = Convert.toList(OrderListVo.class, list);
        return BaseResponse.SUCCESS(vo);
    }


    private LambdaQueryWrapper<PayOrder> getParam(OrderListDTO orderListDTO,Long userId,Integer isShow){
        LambdaQueryWrapper<PayOrder> queryOrderList = new LambdaQueryWrapper<>();
        queryOrderList.eq(orderListDTO.getPayType() != null, PayOrder::getPayType, orderListDTO.getPayType());
        if(orderListDTO.getPayStatus() != null){
            queryOrderList.eq(PayOrder::getPayStatus, orderListDTO.getPayStatus());
        }else if (null != isShow && HiddenEnum.SHOW.getValue() == isShow){
            queryOrderList.in(PayOrder::getPayStatus, PayStatusEnum.LOADING.getValue(),PayStatusEnum.SUCCESS.getValue());
        }

        queryOrderList.eq(userId != null, PayOrder::getUserId, userId);
        queryOrderList.eq(isShow != null, PayOrder::getIsShow, isShow);
        queryOrderList.between((null != orderListDTO.getStartTime()
                && null != orderListDTO.getEndTime()), PayOrder::getCreatedTime, orderListDTO.getStartTime(), orderListDTO.getEndTime());
        queryOrderList.and(StringUtils.isNotBlank(orderListDTO.getOrderQuery()),
                wrapper -> wrapper.like(PayOrder::getGoodsName, orderListDTO.getOrderQuery())
                        .or().like(PayOrder::getBizOrderNo, orderListDTO.getOrderQuery()));

        queryOrderList.orderByDesc(PayOrder::getCreatedTime);
        return queryOrderList;
    }

    @Override
    public BaseResponse<OrderDetailVo> getOrderResult(String bizOrderNo) {
        LambdaQueryWrapper<PayOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PayOrder::getBizOrderNo,bizOrderNo);
        PayOrder payOrder = getOne(queryWrapper);
        if(null != payOrder){
            //返回订单信息
            OrderDetailVo vo = Convert.convert(OrderDetailVo.class,payOrder);
            return BaseResponse.SUCCESS(vo);
        }else{
            return BaseResponse.FAIL("订单查询失败");
        }
    }

    @Override
    @Transactional
    public BaseResponse<Boolean> refreshPayStatus(OrderPayDTO orderPayDTO) {
        LambdaQueryWrapper<PayOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PayOrder::getBizOrderNo, orderPayDTO.getBizOrderNo());
        queryWrapper.eq(PayOrder::getIsShow, HiddenEnum.SHOW.getValue());
        queryWrapper.eq(PayOrder::getPayStatus, PayStatusEnum.LOADING.getValue());
        PayOrder payOrder = getOne(queryWrapper);
        if (null != payOrder) {
            //调用支付
            PayParamDTO<PayOrder> payParamDTO = new PayParamDTO<>();
            payParamDTO.setPayMethod(PayMethodEnum.ORDER_QUERY.getMethod());
            payParamDTO.setSdkType(payOrder.getSdkType());
            payParamDTO.setPayType(payOrder.getPayType());
            payParamDTO.setPaySdkVersion("1.0");
            //设置第三方账单描述
            payParamDTO.setData(payOrder);
            OrderQueryResult queryResult = PayInvoke.invoke(payParamDTO);
            if (queryResult.getTradeStatus()) {
                //修改状态
                payOrder.setPayStatus(PayStatusEnum.SUCCESS.getValue());
                payOrder.setPayTime(LocalDateTime.now());
                boolean bool = updateById(payOrder);
                if (bool && (payOrder.getNoticeStatus().equals(NoticeStatusEnum.GETREADY.getValue()) || payOrder.getNoticeStatus().equals(NoticeStatusEnum.FAIL.getValue()))) {
                    applicationContext.publishEvent(new NoticeThirdPartyBizEvent(this, payOrder));
                }
                //==================MQ发送
                sendMqService.sendStatus(payOrder.getUserId(),payOrder.getBizOrderNo(), StatusPushTypeEnum.ORDER,payOrder.getPayStatus(),null);
            }
            return BaseResponse.SUCCESS(queryResult.getTradeStatus());
        } else {
            return BaseResponse.FAIL("订单查询失败");
        }
    }

    @Override
    @Transactional
    public BaseResponse<Map<String,String>> updateCallback(OrderCallbackDTO orderCallbackDTO) {
        //返回结果
        //渠道回调验签
        Map<String,String> map = new HashMap<>();
        PayParamDTO<Object> payParamDTO = new PayParamDTO<>();
        payParamDTO.setSdkType(orderCallbackDTO.getSdkType());
        payParamDTO.setPayType(orderCallbackDTO.getPayType());
        payParamDTO.setPayMethod(PayMethodEnum.CALLBACK_VALID_SIGNATURE.getMethod());
        payParamDTO.setData(orderCallbackDTO.getData());
        CallbackSignatureValidResult result = PayInvoke.invoke(payParamDTO);
        if (result.getValidFlag() && result.getTradeStatus()) {
            log.info("验签结束"+ result.getOrderNo());
            map.put("bizOrderNo",result.getBizOrderNo());
            map.put("payCode",result.getOrderNo());
            return BaseResponse.SUCCESS(map);
        } else {
            return BaseResponse.FAIL(map);
        }
    }

    @Override
    @Transactional
    public BaseResponse<Map<String, String>> appPayCallback(OrderCallbackDTO orderCallbackDTO) {
        //返回结果
        //渠道回调验签
        log.info("开始验签");
        PayParamDTO<Object> payParamDTO = new PayParamDTO<>();
        payParamDTO.setSdkType(orderCallbackDTO.getSdkType());
        payParamDTO.setPayType(orderCallbackDTO.getPayType());
        payParamDTO.setPayMethod(PayMethodEnum.APP_CALLBACK_VALID_SIGNATURE.getMethod());
        payParamDTO.setData(orderCallbackDTO.getData());
        Map<String, String> result = PayInvoke.invoke(payParamDTO);
        log.info("验签结束"+ result);
        return BaseResponse.SUCCESS(result);
    }

    /**
     　* @description: 获取回调地址
     　* @param ${tags}
     　* @author cyl
     　* @date 2023年3月21日 18:21:34
     */
    private String getPayCallbackUrl(int sdkType, int payType){
        String payCallbackUrl = null;
        switch (PaySdkTypeEnum.getItem(sdkType)){
            case OFFICIAL:
                if (PayTypeEnum.ALIPAY.getValue() == payType){
                    payCallbackUrl = aliPayProperties.getPayCallbackUrl();
                }else if (PayTypeEnum.WXPAY.getValue() == payType){
                    payCallbackUrl = wxPayProperties.getPayCallbackUrl();
                }
            break;
        }
        return payCallbackUrl;
    }



    public String processSuccessPayment(JSONObject transaction,Long userId){
        String productId = transaction.getString("productId");
        String transactionId = transaction.getString("transactionId");
        Long purchaseDateMs = transaction.getLong("purchaseDate");

        IosVipRules product = iosVipRulesMapper.selectById(productId);
        if (product == null) {
            return "1";
        }
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("order_no", transactionId);
        queryWrapper.eq("pay_status",1);
        PayOrder payOrder = payOrderMapper.selectOne(queryWrapper);
        if (payOrder != null) {
            return "1";
        }
        BigDecimal totalAmount = product.getDiscountAmount() == null ? product.getVipAmount() : product.getDiscountAmount();
        String outTradeNo = "IJM" + RandomUtil.randomNumbers(13);
        payOrder = new PayOrder();
        payOrder.setBizOrderNo(outTradeNo);
        payOrder.setOrderNo(transactionId);
        payOrder.setOrderMoney(product.getVipAmount());
        payOrder.setRealMoney(totalAmount);
        payOrder.setPayStatus(1);
        payOrder.setPayType(7);
        payOrder.setGoodsName("应用查VIP服务");
        payOrder.setCreatedTime(Instant.ofEpochMilli(purchaseDateMs)
                .atZone(ZoneId.of("Asia/Shanghai"))
                .toLocalDateTime());
        payOrder.setUserId(userId);
        payOrderMapper.insert(payOrder);
        return outTradeNo;
    }


    public static void main(String[] args) {
        System.out.println(NoGenerateUtil.generateNo("IJM", "10002939"));
    }
}
