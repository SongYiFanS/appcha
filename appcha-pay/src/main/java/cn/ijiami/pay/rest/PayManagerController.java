package cn.ijiami.pay.rest;


import cn.ijiami.common.dto.*;
import cn.ijiami.common.vo.FapiaoDetailsVo;
import cn.ijiami.common.vo.FapiaoListVo;
import cn.ijiami.common.vo.OrderDetailVo;
import cn.ijiami.common.vo.OrderListVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.pay.service.IPayFapiaoDetailsService;
import cn.ijiami.pay.service.IPayOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author cyl
 * @since 2023-03-20
 */
@Api(tags = {"管理后台控制器"})
@RestController
@RequestMapping("/manager/pay")
public class PayManagerController {

    @Autowired
    private IPayOrderService iPayOrderService;

    @Autowired
    private IPayFapiaoDetailsService iPayFapiaoDetailsService;


    @ApiOperation(value = "管理-订单详情", notes = "管理-订单详情")
    @GetMapping(value = "/getManagerOrderResult/{bizOrderNo}")
    public BaseResponse<OrderDetailVo> getManagerOrderResult(@PathVariable String bizOrderNo) {
        return iPayOrderService.getOrderResult(bizOrderNo);
    }

    @ApiOperation(value = "订单分页列表", notes = "订单分页列表")
    @PostMapping(value = "/orderPageList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<CommonPageInfo<OrderListVo>> orderPageList(@RequestBody @Valid OrderListDTO orderListDTO) {
        return iPayOrderService.orderPageList(orderListDTO, orderListDTO.getUserId(), null);
    }

    @ApiOperation(value = "发票分页列表", notes = "发票分页列表")
    @PostMapping(value = "/fapiaoPageList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<CommonPageInfo<FapiaoListVo>> fapiaoPageList(@RequestBody @Valid FapiaoListDTO fapiaoListDTO) {
        return iPayFapiaoDetailsService.fapiaoPageList(fapiaoListDTO, fapiaoListDTO.getUserId(), null);
    }

    @ApiOperation(value = "导出订单列表", notes = "订单分页列表")
    @PostMapping(value = "/exportOrderList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<List<OrderListVo>> exportOrderList(@RequestBody @Valid OrderListDTO orderListDTO) {
        return iPayOrderService.exportOrderList(orderListDTO, orderListDTO.getUserId(), null);
    }

    @ApiOperation(value = "导出发票列表", notes = "发票分页列表")
    @PostMapping(value = "/exportFapiaoList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<List<FapiaoListVo>> exportFapiaoList(@RequestBody @Valid FapiaoListDTO fapiaoListDTO) {
        return iPayFapiaoDetailsService.exportFapiaoList(fapiaoListDTO, fapiaoListDTO.getUserId(), null);
    }

    @ApiOperation(value = "获取发票详情", notes = "获取发票详情")
    @PostMapping(value = "/getFapiaoResult", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<FapiaoDetailsVo> getFapiaoResult(@RequestBody @Valid FapiaoDetailDTO fapiaoDetailDTO) {
        return iPayFapiaoDetailsService.getFapiaoResult(fapiaoDetailDTO);
    }

    @ApiOperation(value = "操作开票", notes = "操作开票")
    @PostMapping(value = "/operateFapiao", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> operateFapiao(@RequestBody @Valid FapiaoOperateDTO fapiaoOperateDTO) {
        return iPayFapiaoDetailsService.operateFapiao(fapiaoOperateDTO);
    }

    @ApiOperation(value = "订单状态刷新", notes = "订单状态刷新")
    @PostMapping(value = "/refreshPayStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> refreshPayStatus(@RequestBody @Valid OrderPayDTO orderPayDTO) {
        return iPayOrderService.refreshPayStatus(orderPayDTO);
    }
}
