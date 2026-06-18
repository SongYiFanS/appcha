package cn.ijiami.pay.openfeign;

import cn.ijiami.common.dto.*;
import cn.ijiami.common.vo.FapiaoDetailsVo;
import cn.ijiami.common.vo.FapiaoListVo;
import cn.ijiami.common.vo.OrderDetailVo;
import cn.ijiami.common.vo.OrderListVo;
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
public interface IPayManagerApiService {

    String CONTEXT_PATH = "/appcha-pay";

    String REQUEST_MAPPING = "/manager/pay";

    @ApiOperation(value = "管理-订单详情", notes = "管理-订单详情")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/getManagerOrderResult/{bizOrderNo}")
    BaseResponse<OrderDetailVo> getManagerOrderResult(@PathVariable String bizOrderNo);

    @ApiOperation(value = "订单分页列表", notes = "订单分页列表")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +  "/orderPageList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<CommonPageInfo<OrderListVo>> orderPageList(@RequestBody @Valid OrderListDTO orderListDTO);

    @ApiOperation(value = "发票分页列表", notes = "发票分页列表")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/fapiaoPageList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<CommonPageInfo<FapiaoListVo>> fapiaoPageList(@RequestBody @Valid FapiaoListDTO fapiaoListDTO);

    @ApiOperation(value = "导出订单列表", notes = "订单分页列表")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +  "/exportOrderList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<List<OrderListVo>> exportOrderList(@RequestBody @Valid OrderListDTO orderListDTO);

    @ApiOperation(value = "导出发票列表", notes = "发票分页列表")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/exportFapiaoList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<List<FapiaoListVo>> exportFapiaoList(@RequestBody @Valid FapiaoListDTO fapiaoListDTO);

    @ApiOperation(value = "获取发票详情", notes = "获取发票详情")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/getFapiaoResult", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<FapiaoDetailsVo> getFapiaoResult(@RequestBody @Valid FapiaoDetailDTO fapiaoDetailDTO);

    @ApiOperation(value = "操作开票", notes = "操作开票")
    @PostMapping(value = "/operateFapiao", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Boolean> operateFapiao(@RequestBody @Valid FapiaoOperateDTO fapiaoOperateDTO);

    @ApiOperation(value = "订单状态刷新", notes = "订单状态刷新")
    @PostMapping(value = "/refreshPayStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Boolean> refreshPayStatus(@RequestBody @Valid OrderPayDTO orderPayDTO);
}
