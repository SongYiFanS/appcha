package cn.ijiami.pay.openfeign;

import cn.ijiami.common.dto.*;
import cn.ijiami.common.vo.OrderAddVo;
import cn.ijiami.common.vo.OrderListVo;
import cn.ijiami.common.vo.OrderQrCodeVo;
import cn.ijiami.common.vo.PayOrderVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年4月7日 15:56:32
 */
@RefreshScope
@FeignClient(value = "${ijiami-cloud-pay-server-name:APPCHA-PAY}")
public interface IPayOrderApiService {

    String CONTEXT_PATH = "/appcha-pay";

    String REQUEST_MAPPING = "/api/pay/order";

    @ApiOperation(value = "添加订单", notes = "添加订单")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/add", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<OrderAddVo> add(@RequestBody @Valid OrderAddDTO orderAddDTO);

    @ApiOperation(value = "二维码支付", notes = "二维码支付")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/qrCodePay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<OrderQrCodeVo> qrCodePay(@RequestBody @Valid OrderPayDTO orderPayDTO);

    @ApiOperation(value = "三方通联支付", notes = "三方通联支付")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/thirdPartyPay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<TreeMap<String,String>> thirdPartyPay(@RequestBody @Valid ThirdPartyPayOrderDTO thirdPartyPayOrderDTO);

    @ApiOperation(value = "app官方支付", notes = "app官方支付")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/officialPay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Object> officialPay(@RequestBody @Valid ThirdPartyPayOrderDTO thirdPartyPayOrderDTO);

    @ApiOperation(value = "mini支付", notes = "mini支付")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/miniPay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Object> miniPay(@RequestBody @Valid MiniPayOrderDTO miniPayOrderDTO);

    @ApiOperation(value = "app官方支付", notes = "app官方支付")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/applePay", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<String> applePay(@RequestBody @Valid ApplePayDTO applePayDTO);

    @ApiOperation(value = "获取支付订单", notes = "获取支付订单")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/getPayResult/{bizOrderNo}")
    BaseResponse<PayOrderVo> getPayResult(@PathVariable String bizOrderNo);

    @ApiOperation(value = "获取ios支付订单", notes = "获取ios支付订单")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/getIosPayResult/{bizOrderNo}")
    BaseResponse<PayOrderVo> getIosPayResult(@PathVariable String bizOrderNo);

    @ApiOperation(value = "获取ios支付成功订单", notes = "获取ios支付成功订单")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/getIosPaySuccessOrder/{transactionId}")
    BaseResponse<PayOrderVo> getIosPaySuccessOrder(@PathVariable String transactionId);

    @ApiOperation(value = "订单批量隐藏", notes = "订单批量隐藏")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/hiddenOrder", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Boolean> hiddenOrder(@RequestBody @Valid BatchDTO batchDTO);

    @ApiOperation(value = "更新订单状态", notes = "更新订单状态")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/updateOrderStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Boolean> updateOrderStatus(@RequestBody @Valid PayOrderVo payOrderVo);

    @ApiOperation(value = "订单分页列表", notes = "订单分页列表")
    @PostMapping(value =  CONTEXT_PATH + REQUEST_MAPPING + "/orderPageList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<CommonPageInfo<OrderListVo>> orderPageList(@RequestBody @Valid OrderListDTO orderListDTO);

    @ApiOperation(value = "订单列表", notes = "订单列表")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/orderList/{userId}")
    BaseResponse<List<OrderListVo>> orderList(@PathVariable Long userId);


    @ApiOperation(value = "支付统一回调", notes = "支付统一回调")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/updateCallback", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Map<String,String>> updateCallback(@RequestBody @Valid OrderCallbackDTO orderCallbackDTO);

    @ApiOperation(value = "app支付统一回调", notes = "app支付统一回调")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/appPayCallback", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Map<String,String>> appPayCallback(@RequestBody @Valid OrderCallbackDTO orderCallbackDTO);
}
