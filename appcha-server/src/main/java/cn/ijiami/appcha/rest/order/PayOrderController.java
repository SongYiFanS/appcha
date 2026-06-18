package cn.ijiami.appcha.rest.order;


import cn.ijiami.appcha.entity.UserOpenid;
import cn.ijiami.appcha.mapper.UserOpenidMapper;
import cn.ijiami.appcha.service.IVipOrderService;
import cn.ijiami.appcha.util.WxHttpUtils;
import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.*;
import cn.ijiami.common.vo.OrderAddVo;
import cn.ijiami.common.vo.OrderListVo;
import cn.ijiami.common.vo.OrderQrCodeVo;
import cn.ijiami.common.vo.PayOrderVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.pay.openfeign.IPayOrderApiService;
import cn.ijiami.user.openfeign.IUserVipService;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.TreeMap;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author cyl
 * @since 2023-03-20
 */
@RestController
@Api(tags = {"订单控制器"})
@RequestMapping("/api/pay/order")
public class PayOrderController {

    @Autowired
    private IPayOrderApiService iPayOrderApiService;

    @Autowired
    private IVipOrderService vipOrderService;

    @Autowired
    private IUserVipService userVipService;

    @Autowired
    private UserOpenidMapper userOpenidMapper;

    @Autowired
    private WxHttpUtils wxHttpUtils;

    @ApiOperation(value = "添加订单", notes = "添加订单")
    @PostMapping(value = "/add", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<OrderAddVo> add(@RequestBody @Valid OrderAddDTO orderAddDTO) {
        Long userId = UserContextHolder.getUserId();
        orderAddDTO.setUserId(userId);
        return iPayOrderApiService.add(orderAddDTO);
    }

    @ApiOperation(value = "二维码支付", notes = "二维码支付")
    @PostMapping(value = "/qrCodePay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<OrderQrCodeVo> qrCodePay(@RequestBody @Valid UserVipDTO userVipDTO) {
        Long userId = UserContextHolder.getUserId();
        if(userId == null){
            throw new AppchaCustomException("请先登录");
        }
        userVipDTO.setUserId(userId);
        //下单
        BaseResponse<OrderAddVo> response = vipOrderService.create(userVipDTO);
        OrderAddVo orderAddVo = response.getData();
        if(orderAddVo == null){
            throw new AppchaCustomException("创建订单失败");
        }
        //获取二维码
        OrderPayDTO orderPayDTO = new OrderPayDTO();
        orderPayDTO.setPayType(userVipDTO.getPayType());
        orderPayDTO.setBizOrderNo(orderAddVo.getBizOrderNo());
        return iPayOrderApiService.qrCodePay(orderPayDTO);
    }


    @ApiOperation(value = "通联支付添加订单", notes = "通联支付添加订单")
    @PostMapping(value = "/thirdPartyPay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<TreeMap<String,String>> thirdPartyPay(@RequestBody @Valid ThirdPartyPayOrderDTO thirdPartyPayOrderDTO) {
        Long userId = UserContextHolder.getUserId();
        if(userId == null){
            throw new AppchaCustomException("请先登录");
        }
        thirdPartyPayOrderDTO.setUserId(userId);
        try {
            return iPayOrderApiService.thirdPartyPay(thirdPartyPayOrderDTO);
        }catch (Exception e){
            return BaseResponse.FAIL("下单失败");
        }
    }

    @ApiOperation(value = "官方支付添加订单", notes = "官方支付添加订单")
    @PostMapping(value = "/officialPay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Object> officialPay(@RequestBody @Valid ThirdPartyPayOrderDTO thirdPartyPayOrderDTO){
        Long userId = UserContextHolder.getUserId();
        if(userId == null){
            throw new AppchaCustomException("请先登录");
        }
        thirdPartyPayOrderDTO.setUserId(userId);
        try {
            return iPayOrderApiService.officialPay(thirdPartyPayOrderDTO);
        }catch (Exception e){
            return BaseResponse.FAIL("下单失败");
        }
    }

    @ApiOperation(value = "小程序支付添加订单", notes = "小程序支付添加订单")
    @PostMapping(value = "/miniPay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Object> miniPay(@RequestBody @Valid MiniPayOrderDTO miniPayOrderDTO){
        Long userId = UserContextHolder.getUserId();
        if(userId == null){
            throw new AppchaCustomException("请先登录");
        }
        miniPayOrderDTO.setUserId(userId);

        if(miniPayOrderDTO.getPayType() == 1){

        }else {
            JSONObject json = wxHttpUtils.getOpenId(miniPayOrderDTO.getCode());
            String openid = json.getString("openid");

            QueryWrapper<UserOpenid> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id",userId);
            queryWrapper.eq("openid",openid);
            UserOpenid userOpenid = userOpenidMapper.selectOne(queryWrapper);
            if(userOpenid == null){
                UserOpenid userOpenid1 = new UserOpenid();
                userOpenid1.setOpenid(openid);
                userOpenid1.setUserId(userId);
                userOpenid1.setCreateTime(LocalDateTime.now());
                userOpenidMapper.insert(userOpenid1);
            }
            miniPayOrderDTO.setOpenId(openid);
        }
        try {
            return iPayOrderApiService.miniPay(miniPayOrderDTO);
        }catch (Exception e){
            return BaseResponse.FAIL("下单失败");
        }
    }


    @ApiOperation(value = "苹果内购", notes = "苹果内购")
    @PostMapping(value = "/applePay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Object> applePay(@RequestBody @Valid ApplePayDTO applePayDTO){
        Long userId = UserContextHolder.getUserId();
        if(userId == null){
            throw new AppchaCustomException("请先登录");
        }
        applePayDTO.setUserId(userId);
        try {
            BaseResponse<String> response = iPayOrderApiService.applePay(applePayDTO);
            if(response.getStatus() == 200){
                String outTradeNo = response.getData();
                if(!"1".equals(outTradeNo)){
                    BaseResponse<PayOrderVo> orderAddVoBaseResponse = iPayOrderApiService.getIosPayResult(outTradeNo);
                    PayOrderVo payOrderVo = orderAddVoBaseResponse.getData();
                    if (payOrderVo != null) {
                        if (payOrderVo.getPayStatus() == 1) {
                            UserVipDTO userVipDTO = new UserVipDTO();
                            userVipDTO.setIosVipRulesId(payOrderVo.getIosGoodsId());
                            userVipDTO.setPayType(payOrderVo.getPayType());
                            userVipDTO.setUserId(userId);
                            userVipService.saveIosUserVip(userVipDTO);
                        }
                    }
                }else {
                    return BaseResponse.FAIL("该笔订单已订购或者产品id不存在");
                }
            }
            return BaseResponse.SUCCESS("SUCCESS");
        }catch (Exception e){
            return BaseResponse.FAIL("下单失败");
        }
    }


    @ApiOperation(value = "获取支付订单", notes = "获取支付订单")
    @GetMapping(value = "/getPayResult/{bizOrderNo}", produces = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<PayOrderVo> getPayResult(@PathVariable String bizOrderNo) {
        return iPayOrderApiService.getPayResult(bizOrderNo);
    }

    @ApiOperation(value = "订单批量隐藏", notes = "订单批量隐藏")
    @PostMapping(value = "/hiddenOrder", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> hiddenOrder(@RequestBody @Valid BatchDTO batchDTO) {
        Long userId = UserContextHolder.getUserId();
        batchDTO.setUserId(userId);
        return iPayOrderApiService.hiddenOrder(batchDTO);
    }

    @ApiOperation(value = "订单分页列表", notes = "订单分页列表")
    @PostMapping(value = "/orderPageList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<CommonPageInfo<OrderListVo>> orderPageList(@RequestBody @Valid OrderListDTO orderListDTO) {
        Long userId = UserContextHolder.getUserId();
        orderListDTO.setUserId(userId);
        BaseResponse<CommonPageInfo<OrderListVo>> voList = iPayOrderApiService.orderPageList(orderListDTO);
        //折扣问题，需要discountRatio*10
        if (voList != null && voList.getData() != null && voList.getData().getList() != null) {
            voList.getData().getList().forEach(vo -> {
                if(vo != null && vo.getDiscountRatio() != null){
                    vo.setDiscountRatio(vo.getDiscountRatio()*10);
                }
            });
        }
        return voList;
    }


    @ApiOperation(value = "订单列表", notes = "订单列表")
    @GetMapping(value = "/orderList")
    public BaseResponse<List<OrderListVo>> orderList() {
        Long userId = UserContextHolder.getUserId();
        return iPayOrderApiService.orderList(userId);
    }
}
