package cn.ijiami.appcha.rest.invoice;

import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.BatchDTO;
import cn.ijiami.common.dto.FapiaoAddDTO;
import cn.ijiami.common.dto.FapiaoDetailDTO;
import cn.ijiami.common.dto.FapiaoListDTO;
import cn.ijiami.common.vo.FapiaoAddDetailsVo;
import cn.ijiami.common.vo.FapiaoDetailsVo;
import cn.ijiami.common.vo.FapiaoListVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.pay.openfeign.IPayFapiaoApiService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月27日 11:47:05
 */
@Api(tags = {"发票控制器"})
@RestController
@RequestMapping("/api/pay/fapiao")
public class PayFapiaoController {

    @Autowired
    private IPayFapiaoApiService iPayFapiaoApiService;

    @ApiOperation(value = "发票批量申请", notes = "发票批量申请")
    @PostMapping(value = "/batchFapiaoDetails", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<FapiaoAddDetailsVo> batchFapiaoDetails(@RequestBody @Valid BatchDTO batchDTO) {
        Long userId = UserContextHolder.getUserId();
        batchDTO.setUserId(userId);
        return iPayFapiaoApiService.batchFapiaoDetails(batchDTO);
    }

    @ApiOperation(value = "添加发票", notes = "添加发票")
    @PostMapping(value = "/addFapiao", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> addFapiao(@RequestBody @Valid FapiaoAddDTO fapiaoAddDTO) {
        Long userId = UserContextHolder.getUserId();
        fapiaoAddDTO.setUserId(userId);
        return iPayFapiaoApiService.addFapiao(fapiaoAddDTO);
    }

    @ApiOperation(value = "发票分页列表", notes = "发票分页列表")
    @PostMapping(value = "/fapiaoPageList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<CommonPageInfo<FapiaoListVo>> fapiaoPageList(@RequestBody @Valid FapiaoListDTO fapiaoListDTO) {
        Long userId = UserContextHolder.getUserId();
        fapiaoListDTO.setUserId(userId);
        return iPayFapiaoApiService.fapiaoPageList(fapiaoListDTO);
    }

    @ApiOperation(value = "发票批量隐藏", notes = "发票批量隐藏")
    @PostMapping(value = "/hiddenFapiao", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> hiddenFapiao(@RequestBody @Valid BatchDTO batchDTO) {
        Long userId = UserContextHolder.getUserId();
        batchDTO.setUserId(userId);
        return iPayFapiaoApiService.hiddenFapiao(batchDTO);
    }

    @ApiOperation(value = "获取发票详情", notes = "获取发票详情")
    @PostMapping(value = "/getFapiaoResult", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<FapiaoDetailsVo> getFapiaoResult(@RequestBody @Valid FapiaoDetailDTO fapiaoDetailDTO) {
        Long userId = UserContextHolder.getUserId();
        fapiaoDetailDTO.setUserId(userId);
        return iPayFapiaoApiService.getFapiaoResult(fapiaoDetailDTO);
    }
}
