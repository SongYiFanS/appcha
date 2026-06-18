package cn.ijiami.pay.rest;


import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.*;
import cn.ijiami.common.vo.OrderAddVo;
import cn.ijiami.common.vo.OrderListVo;
import cn.ijiami.common.vo.OrderQrCodeVo;
import cn.ijiami.common.vo.PayOrderVo;
import cn.ijiami.framework.common.enums.HiddenEnum;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.pay.entity.PayOrder;
import cn.ijiami.pay.service.IPayOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author cyl
 * @since 2023-03-20
 */
@Api(tags = {"订单控制器"})
@RestController
@RequestMapping("/api/pay/order")
public class PayOrderController {

    @Autowired
    private IPayOrderService iPayOrderService;

    @ApiOperation(value = "添加订单", notes = "添加订单")
    @PostMapping(value = "/add", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<OrderAddVo> add(@RequestBody @Valid OrderAddDTO orderAddDTO) {
        return iPayOrderService.saveOrder(orderAddDTO);
    }


    @ApiOperation(value = "通联支付添加订单", notes = "通联支付添加订单")
    @PostMapping(value = "/thirdPartyPay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<TreeMap<String,String>> thirdPartyPay(@RequestBody @Valid ThirdPartyPayOrderDTO thirdPartyPayOrderDTO) {
        try {
            TreeMap<String,String> map = iPayOrderService.thirdPartyPay(thirdPartyPayOrderDTO);
            return BaseResponse.SUCCESS(map);
        }catch (Exception e){
            return BaseResponse.FAIL("下单失败");
        }
    }

    @ApiOperation(value = "官方支付添加订单", notes = "官方支付添加订单")
    @PostMapping(value = "/officialPay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Object> officialPay(@RequestBody @Valid ThirdPartyPayOrderDTO thirdPartyPayOrderDTO){
        try {
            Object pay = iPayOrderService.officialPay(thirdPartyPayOrderDTO);
            return BaseResponse.SUCCESS(pay);
        }catch (Exception e){
            return BaseResponse.FAIL("下单失败");
        }
    }

    @ApiOperation(value = "小程序支付添加订单", notes = "官方支付添加订单")
    @PostMapping(value = "/miniPay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Object> miniPay(@RequestBody @Valid MiniPayOrderDTO miniPayOrderDTO){
        try {
            Object pay = iPayOrderService.miniPay(miniPayOrderDTO);
            return BaseResponse.SUCCESS(pay);
        }catch (Exception e){
            return BaseResponse.FAIL("下单失败");
        }
    }


    @ApiOperation(value = "苹果内购", notes = "苹果内购")
    @PostMapping(value = "/applePay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<String> applePay(@RequestBody @Valid ApplePayDTO applePayDTO){
        return iPayOrderService.applePay(applePayDTO);
    }


    @ApiOperation(value = "二维码支付", notes = "二维码支付")
    @PostMapping(value = "/qrCodePay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<OrderQrCodeVo> qrCodePay(@RequestBody @Valid OrderPayDTO orderPayDTO) {
        return iPayOrderService.qrCodePay(orderPayDTO);
    }

    @ApiOperation(value = "获取支付订单", notes = "获取支付订单")
    @GetMapping(value = "/getPayResult/{bizOrderNo}")
    public BaseResponse<PayOrderVo> getPayResult(@PathVariable String bizOrderNo) {
        return iPayOrderService.getPayResult(bizOrderNo);
    }

    @ApiOperation(value = "获取ios支付订单", notes = "获取ios支付订单")
    @GetMapping(value = "/getIosPayResult/{bizOrderNo}")
    public BaseResponse<PayOrderVo> getIosPayResult(@PathVariable String bizOrderNo) {
        return iPayOrderService.getIosPayResult(bizOrderNo);
    }

    @ApiOperation(value = "获取ios支付成功订单并将其修改为未支付", notes = "获取ios支付成功订单并将其修改为未支付")
    @GetMapping(value = "/getIosPaySuccessOrder/{transactionId}")
    public BaseResponse<PayOrderVo> getIosPaySuccessOrder(@PathVariable String transactionId) {
        return iPayOrderService.getPaySuccessOrder(transactionId);
    }

    @ApiOperation(value = "订单批量隐藏", notes = "订单批量隐藏")
    @PostMapping(value = "/hiddenOrder", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> hiddenOrder(@RequestBody @Valid BatchDTO batchDTO) {
        return iPayOrderService.hiddenOrder(batchDTO);
    }

    @ApiOperation(value = "订单批量隐藏", notes = "订单批量隐藏")
    @PostMapping(value = "/updateOrderStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> updateOrderStatus(@RequestBody @Valid PayOrderVo payOrderVo) {
        return iPayOrderService.updateOrderStatus(payOrderVo);
    }

    @ApiOperation(value = "订单分页列表", notes = "订单分页列表")
    @PostMapping(value = "/orderPageList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<CommonPageInfo<OrderListVo>> orderPageList(@RequestBody @Valid OrderListDTO orderListDTO) {
        return iPayOrderService.orderPageList(orderListDTO, orderListDTO.getUserId(), HiddenEnum.SHOW.getValue());
    }

    @ApiOperation(value = "订单列表", notes = "订单列表")
    @GetMapping(value = "/orderList/{userId}")
    public BaseResponse<List<OrderListVo>> orderList(@PathVariable Long userId) {
        try{
            List<OrderListVo> orderListVoList = iPayOrderService.orderList(userId);
            return BaseResponse.SUCCESS(orderListVoList);
        }catch (Exception e){
            return BaseResponse.FAIL("订单查询失败");
        }
    }

    @ApiOperation(value = "支付统一回调", notes = "支付统一回调")
    @PostMapping(value = "/updateCallback", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Map<String,String>> updateCallback(@RequestBody @Valid OrderCallbackDTO orderCallbackDTO) {
        return iPayOrderService.updateCallback(orderCallbackDTO);
    }

    @ApiOperation(value = "app支付统一回调", notes = "支付统一回调")
    @PostMapping(value = "/appPayCallback", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Map<String,String>> appPayCallback(@RequestBody @Valid OrderCallbackDTO orderCallbackDTO) {
        return iPayOrderService.appPayCallback(orderCallbackDTO);
    }
}
