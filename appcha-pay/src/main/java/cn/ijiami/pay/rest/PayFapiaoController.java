package cn.ijiami.pay.rest;

import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.BatchDTO;
import cn.ijiami.common.dto.FapiaoAddDTO;
import cn.ijiami.common.dto.FapiaoDetailDTO;
import cn.ijiami.common.dto.FapiaoListDTO;
import cn.ijiami.common.enums.FapiaoClassifyEnum;
import cn.ijiami.common.enums.FapiaoTypeEnum;
import cn.ijiami.common.vo.FapiaoAddDetailsVo;
import cn.ijiami.common.vo.FapiaoDetailsVo;
import cn.ijiami.common.vo.FapiaoListVo;
import cn.ijiami.framework.common.enums.HiddenEnum;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.pay.service.IPayFapiaoDetailsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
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
    private IPayFapiaoDetailsService iPayFapiaoDetailsService;

    @ApiOperation(value = "发票批量申请", notes = "发票批量申请")
    @PostMapping(value = "/batchFapiaoDetails", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<FapiaoAddDetailsVo> batchFapiaoDetails(@RequestBody @Valid BatchDTO batchDTO) {
        return iPayFapiaoDetailsService.batchFapiaoDetails(batchDTO);
    }

    @ApiOperation(value = "添加发票", notes = "添加发票")
    @PostMapping(value = "/addFapiao", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> addFapiao(@RequestBody @Valid FapiaoAddDTO fapiaoAddDTO) {
        try {
            if (fapiaoAddDTO.getFapiaoClassify() == FapiaoClassifyEnum.SPECIAL.getValue()) {
                if(StringUtils.isEmpty(fapiaoAddDTO.getCompanyAddress())){
                    throw new AppchaCustomException("公司地址不能为空");
                }
                if(StringUtils.isEmpty(fapiaoAddDTO.getCompanyTel())){
                    throw new AppchaCustomException("公司电话不能为空");
                }
                if(StringUtils.isEmpty(fapiaoAddDTO.getOpenBank())){
                    throw new AppchaCustomException("开户行不能为空");
                }
                if(StringUtils.isEmpty(fapiaoAddDTO.getBankAccount())){
                    throw new AppchaCustomException("银行账户不能为空");
                }
            }
            switch (FapiaoTypeEnum.getItem(fapiaoAddDTO.getFapiaoType())) {
                case INTERNET:
                    if(StringUtils.isEmpty(fapiaoAddDTO.getReceiveEmail())){
                        throw new AppchaCustomException("收件人邮箱不能为空");
                    }
                    break;
                case PAPER:
                    if(StringUtils.isEmpty(fapiaoAddDTO.getReceiveUserName())){
                        throw new AppchaCustomException("收件人名称不能为空");
                    }
                    if(StringUtils.isEmpty(fapiaoAddDTO.getReceiveAddress())){
                        throw new AppchaCustomException("收件人地址不能为空");
                    }
                    break;
            }
            return iPayFapiaoDetailsService.addFapiao(fapiaoAddDTO);
        } catch (Exception e) {
            return BaseResponse.FAIL(e.getMessage());
        }
    }

    @ApiOperation(value = "发票分页列表", notes = "发票分页列表")
    @PostMapping(value = "/fapiaoPageList", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<CommonPageInfo<FapiaoListVo>> fapiaoPageList(@RequestBody @Valid FapiaoListDTO fapiaoListDTO) {
        return iPayFapiaoDetailsService.fapiaoPageList(fapiaoListDTO, fapiaoListDTO.getUserId(), HiddenEnum.SHOW.getValue());
    }

    @ApiOperation(value = "发票批量隐藏", notes = "发票批量隐藏")
    @PostMapping(value = "/hiddenFapiao", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> hiddenFapiao(@RequestBody @Valid BatchDTO batchDTO) {
        return iPayFapiaoDetailsService.hiddenFapiao(batchDTO);
    }

    @ApiOperation(value = "获取发票详情", notes = "获取发票详情")
    @PostMapping(value = "/getFapiaoResult", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<FapiaoDetailsVo> getFapiaoResult(@RequestBody @Valid FapiaoDetailDTO fapiaoDetailDTO) {

        if(StringUtils.isEmpty(fapiaoDetailDTO.getBizFapiaoNo())){
            throw new AppchaCustomException("发票号不能为空");
        }
        fapiaoDetailDTO.setUserId(fapiaoDetailDTO.getUserId());
        fapiaoDetailDTO.setIsShow(HiddenEnum.SHOW.getValue());
        return iPayFapiaoDetailsService.getFapiaoResult(fapiaoDetailDTO);
    }
}
