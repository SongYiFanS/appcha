package cn.ijiami.pay.openfeign;

import cn.ijiami.common.dto.BatchDTO;
import cn.ijiami.common.dto.FapiaoAddDTO;
import cn.ijiami.common.dto.FapiaoDetailDTO;
import cn.ijiami.common.dto.FapiaoListDTO;
import cn.ijiami.common.vo.FapiaoAddDetailsVo;
import cn.ijiami.common.vo.FapiaoDetailsVo;
import cn.ijiami.common.vo.FapiaoListVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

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
public interface IPayFapiaoApiService {

    String CONTEXT_PATH = "/appcha-pay";

    String REQUEST_MAPPING = "/api/pay/fapiao";

    @ApiOperation(value = "发票批量申请", notes = "发票批量申请")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/batchFapiaoDetails", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<FapiaoAddDetailsVo> batchFapiaoDetails(@RequestBody @Valid BatchDTO batchDTO);

    @ApiOperation(value = "添加发票", notes = "添加发票")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/addFapiao", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Boolean> addFapiao(@RequestBody @Valid FapiaoAddDTO fapiaoAddDTO);

    @ApiOperation(value = "发票分页列表", notes = "发票分页列表")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/fapiaoPageList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<CommonPageInfo<FapiaoListVo>> fapiaoPageList(@RequestBody @Valid FapiaoListDTO fapiaoListDTO);

    @ApiOperation(value = "发票批量隐藏", notes = "发票批量隐藏")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/hiddenFapiao", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Boolean> hiddenFapiao(@RequestBody @Valid BatchDTO batchDTO);

    @ApiOperation(value = "获取发票详情", notes = "获取发票详情")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/getFapiaoResult", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<FapiaoDetailsVo> getFapiaoResult(@RequestBody @Valid FapiaoDetailDTO fapiaoDetailDTO);
}
