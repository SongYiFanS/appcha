package cn.ijiami.appcha.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.json.JSONUtil;
import cn.ijiami.appcha.response.OrderPayDetail;
import cn.ijiami.appcha.service.IVipOrderService;
import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.OrderAddDTO;
import cn.ijiami.common.dto.UserVipDTO;
import cn.ijiami.common.vo.OrderAddVo;
import cn.ijiami.common.vo.OrderDetailVo;
import cn.ijiami.common.vo.VipRulesVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.pay.openfeign.IPayManagerApiService;
import cn.ijiami.pay.openfeign.IPayOrderApiService;
import cn.ijiami.user.openfeign.IVipRulesService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * vip订单Service实现
 * @author dzy
 */
@Slf4j
@Service
public class VipOrderServiceImpl implements IVipOrderService {

    @Value("${payService.clientId}")
    private String clientId;

    @Autowired
    private IPayOrderApiService payOrderApiService;

    @Autowired
    private IVipRulesService vipRulesService;

    @Autowired
    private IPayManagerApiService payManagerApiService;


    @Override
    public BaseResponse<OrderAddVo> create(UserVipDTO userVipDTO) {
        //获取上下文用户id
        Long userId = UserContextHolder.getUserId();
        if(userId == null){
            throw new AppchaCustomException("请先登录！");
        }
        if(userVipDTO.getVipRulesId() == null){
            throw new AppchaCustomException("vip规则id不能为空！");
        }
        VipRulesVo vipRules = vipRulesService.findVipRulesDetail(userVipDTO.getVipRulesId());
        if(vipRules == null){
            new AppchaCustomException("未获取到该vip规则");
        }
        // 判断实际下单金额必须大于0
        if(vipRules.getVipAmount() == null || vipRules.getVipAmount().compareTo(BigDecimal.ZERO) < 0){
            return BaseResponse.FAIL("下单金额必须大于0");
        }
        // 折扣
        BigDecimal ratio = BigDecimal.ONE;
        OrderAddDTO orderAddDTO = OrderAddDTO.builder()
                .goodsName(vipRules.getVipName()).clientId(clientId).discountRatio(ratio.doubleValue())
                .orderMoney(vipRules.getVipAmount()).realMoney(vipRules.getDiscountAmount() != null ? vipRules.getDiscountAmount() : vipRules.getVipAmount()).build();
        log.info("orderAddDTO:"+ JSONUtil.toJsonStr(orderAddDTO));
        // 添加订单
        orderAddDTO.setUserId(userId);
        BaseResponse<OrderAddVo> orderAddVoResponse = payOrderApiService.add(orderAddDTO);
        String message = orderAddVoResponse.getMessage();
        if(orderAddVoResponse.getData() == null){
            throw new AppchaCustomException(StringUtils.isBlank(message) ? "下单失败" : message);
        }
        return orderAddVoResponse;
    }

    @Override
    public BaseResponse<OrderPayDetail> queryStatus(String bizOrderNo) {
        //获取上下文用户id
        Long userId = UserContextHolder.getUserId();
        if(userId == null){
            throw new AppchaCustomException("请先登录！");
        }
        BaseResponse<OrderDetailVo> managerOrderResult = payManagerApiService.getManagerOrderResult(bizOrderNo);
        String message = managerOrderResult.getMessage();
        OrderDetailVo data = managerOrderResult.getData();
        if(data == null){
            throw new AppchaCustomException(StringUtils.isBlank(message) ? "查询状态失败" : message);
        }
        //组装支付订单返回信息
        OrderPayDetail orderPayDetail = Convert.convert(OrderPayDetail.class, data);
        return BaseResponse.SUCCESS(orderPayDetail);
    }
}
