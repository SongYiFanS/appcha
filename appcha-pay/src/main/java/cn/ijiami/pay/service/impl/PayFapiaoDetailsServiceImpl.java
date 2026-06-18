package cn.ijiami.pay.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.*;
import cn.ijiami.common.enums.FapiaoOperateEnum;
import cn.ijiami.common.enums.FapiaoStatusEnum;
import cn.ijiami.common.enums.PayStatusEnum;
import cn.ijiami.common.enums.StatusPushTypeEnum;
import cn.ijiami.common.vo.FapiaoAddDetailsVo;
import cn.ijiami.common.vo.FapiaoDetailsVo;
import cn.ijiami.common.vo.FapiaoListVo;
import cn.ijiami.framework.common.enums.HiddenEnum;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.framework.kit.utils.NoGenerateUtil;
import cn.ijiami.pay.entity.PayFapiaoCompany;
import cn.ijiami.pay.entity.PayFapiaoDetails;
import cn.ijiami.pay.entity.PayOrder;
import cn.ijiami.pay.mapper.PayFapiaoDetailsMapper;
import cn.ijiami.pay.service.IPayFapiaoCompanyService;
import cn.ijiami.pay.service.IPayFapiaoDetailsService;
import cn.ijiami.pay.service.IPayOrderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author cyl
 * @since 2023-03-27
 */
@Service
public class PayFapiaoDetailsServiceImpl extends ServiceImpl<PayFapiaoDetailsMapper, PayFapiaoDetails> implements IPayFapiaoDetailsService {

    @Autowired
    private IPayOrderService iPayOrderService;

    @Autowired
    private IPayFapiaoCompanyService iPayFapiaoCompanyService;

    @Autowired
    private SendMqService sendMqService;

    @Override
    public BaseResponse<FapiaoAddDetailsVo> batchFapiaoDetails(BatchDTO batchDTO) {
        List<PayOrder> list = getPayOrder(batchDTO.getBizNos(), batchDTO.getUserId());
        if (null != list && list.size() > 0) {
            FapiaoAddDetailsVo vo = new FapiaoAddDetailsVo();
            List<String> bizOrderNos =
                list.stream().map(payOrder -> payOrder.getBizOrderNo()).collect(Collectors.toList());
            vo.setBizOrderNos(bizOrderNos);
            BigDecimal sumMoney = list.stream().map(PayOrder::getRealMoney).reduce(BigDecimal.ZERO, BigDecimal::add);
            vo.setFapiaoMoney(sumMoney);
            return BaseResponse.SUCCESS(vo);
        } else {
            return BaseResponse.FAIL("选择的订单数据有误");
        }
    }

    @Override public BaseResponse<Boolean> addFapiao(FapiaoAddDTO fapiaoAddDTO) {
        List<PayOrder> list = getPayOrder(fapiaoAddDTO.getBizNos(), fapiaoAddDTO.getUserId());
        if (null != list && list.size() > 0) {
            Set<String> bizOrderNos =
                list.stream().map(payOrder -> payOrder.getBizOrderNo()).collect(Collectors.toSet());
            BigDecimal sumMoney = list.stream().map(PayOrder::getRealMoney).reduce(BigDecimal.ZERO, BigDecimal::add);
            //添加发票信息
            PayFapiaoDetails details = Convert.convert(PayFapiaoDetails.class, fapiaoAddDTO);
            details.setBizFapiaoNo(NoGenerateUtil.generateNo("IJMFP", fapiaoAddDTO.getUserId().toString()));
            details.setBizOrderNos(StrUtil.join(",", bizOrderNos));
            details.setCreatedTime(LocalDateTime.now());
            details.setFapiaoMoney(sumMoney);
            details.setUserId(fapiaoAddDTO.getUserId());
            save(details);
            //更新订单的发票状态
            PayOrder payOrder = PayOrder.builder().fapiaoStatus(FapiaoStatusEnum.WAITING.getValue()).build();
            LambdaQueryWrapper<PayOrder> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.in(PayOrder::getBizOrderNo, bizOrderNos);
            iPayOrderService.update(payOrder, orderWrapper);
            //保存公司详细信息用于以后查询
            LambdaQueryWrapper<PayFapiaoCompany> companyWrapper = new LambdaQueryWrapper<>();
            companyWrapper.eq(PayFapiaoCompany::getCompanyName, fapiaoAddDTO.getCompanyName());
            companyWrapper.eq(PayFapiaoCompany::getTaxpayNo, fapiaoAddDTO.getTaxpayNo());
            PayFapiaoCompany company = Convert.convert(PayFapiaoCompany.class, fapiaoAddDTO);
            iPayFapiaoCompanyService.saveOrUpdate(company, companyWrapper);
            return BaseResponse.SUCCESS(true);
        } else {
            return BaseResponse.FAIL("选择的订单数据有误");
        }
    }

    @Override
    public BaseResponse<CommonPageInfo<FapiaoListVo>> fapiaoPageList(FapiaoListDTO fapiaoListDTO, Long userId, Integer isShow) {
        LambdaQueryWrapper<PayFapiaoDetails> queryFapiaoList = getParam(fapiaoListDTO,userId,isShow);
        PageHelper.startPage(Integer.valueOf(fapiaoListDTO.getPage().toString()), Integer.valueOf(fapiaoListDTO.getRows().toString()));
        List<PayFapiaoDetails> list = list(queryFapiaoList);
        PageInfo<PayFapiaoDetails> pageInfo = new PageInfo<>(list);
        List<FapiaoListVo> vo = Convert.toList(FapiaoListVo.class, pageInfo.getList());
        CommonPageInfo<FapiaoListVo> commonPageInfo = Convert.convert(CommonPageInfo.class, pageInfo);
        commonPageInfo.setList(vo);
        return BaseResponse.SUCCESS(commonPageInfo);
    }
    @Override
    public BaseResponse<List<FapiaoListVo>> exportFapiaoList(FapiaoListDTO fapiaoListDTO,Long userId, Integer isShow) {
        LambdaQueryWrapper<PayFapiaoDetails> queryFapiaoList = getParam(fapiaoListDTO,userId,isShow);
        PageHelper.startPage(Integer.valueOf(fapiaoListDTO.getPage().toString()), Integer.valueOf(fapiaoListDTO.getRows().toString()));
        List<PayFapiaoDetails> list = list(queryFapiaoList);
        List<FapiaoListVo> vo = Convert.toList(FapiaoListVo.class, list);
        return BaseResponse.SUCCESS(vo);
    }

    private LambdaQueryWrapper<PayFapiaoDetails> getParam(FapiaoListDTO fapiaoListDTO,Long userId, Integer isShow){
        LambdaQueryWrapper<PayFapiaoDetails> queryFapiaoList = new LambdaQueryWrapper<>();
        queryFapiaoList.eq(fapiaoListDTO.getFapiaoClassify() != null, PayFapiaoDetails::getFapiaoClassify,
                fapiaoListDTO.getFapiaoClassify());
        queryFapiaoList
                .eq(fapiaoListDTO.getFapiaoType() != null, PayFapiaoDetails::getFapiaoType, fapiaoListDTO.getFapiaoType());
        queryFapiaoList.eq(fapiaoListDTO.getFapiaoStatus() != null, PayFapiaoDetails::getFapiaoStatus,
                fapiaoListDTO.getFapiaoStatus());
        queryFapiaoList.eq(userId != null, PayFapiaoDetails::getUserId, userId);
        queryFapiaoList.eq(isShow != null, PayFapiaoDetails::getIsShow, isShow);
        queryFapiaoList.between((null != fapiaoListDTO.getStartTime() && null != fapiaoListDTO.getEndTime()),
                PayFapiaoDetails::getCreatedTime, fapiaoListDTO.getStartTime(), fapiaoListDTO.getEndTime());
        queryFapiaoList.and(StringUtils.isNotBlank(fapiaoListDTO.getFapiaoQuery()),wrapper -> wrapper
                .like(PayFapiaoDetails::getBizFapiaoNo,
                        fapiaoListDTO.getFapiaoQuery()).or()
                .like(PayFapiaoDetails::getBizOrderNos,
                        fapiaoListDTO.getFapiaoQuery()));

        queryFapiaoList.orderByDesc(PayFapiaoDetails::getCreatedTime);

        return queryFapiaoList;
    }

    @Override
    public BaseResponse<Boolean> hiddenFapiao(BatchDTO batchDTO) {
        LambdaQueryWrapper<PayFapiaoDetails> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(PayFapiaoDetails::getBizFapiaoNo, batchDTO.getBizNos());
        queryWrapper.eq(PayFapiaoDetails::getIsShow, HiddenEnum.SHOW.getValue());
        queryWrapper.ne(PayFapiaoDetails::getFapiaoStatus, FapiaoStatusEnum.START.getValue());
        queryWrapper.eq(PayFapiaoDetails::getUserId, batchDTO.getUserId());
        List<PayFapiaoDetails> list = list(queryWrapper);
        if (null != list && list.size() > 0) {
            Set<String> bizOrderNos = new HashSet<>();
            list.stream()
                .forEach(payFapiaoDetails -> bizOrderNos.addAll(StrUtil.split(payFapiaoDetails.getBizOrderNos(), ",")));
            List<PayFapiaoDetails> updateOrder = list.stream().map(payFapiaoDetails -> {
                PayFapiaoDetails fapiaoDetails = new PayFapiaoDetails();
                fapiaoDetails.setId(payFapiaoDetails.getId());
                fapiaoDetails.setIsShow(HiddenEnum.HIDDEN.getValue());
                return fapiaoDetails;
            }).collect(Collectors.toList());
            boolean bool = updateBatchById(updateOrder);

            //更新订单的发票状态
            PayOrder payOrder = PayOrder.builder().fapiaoStatus(FapiaoStatusEnum.NOTSTART.getValue()).build();
            LambdaQueryWrapper<PayOrder> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.in(PayOrder::getBizOrderNo, bizOrderNos);
            orderWrapper.eq(PayOrder::getFapiaoStatus, FapiaoStatusEnum.WAITING.getValue());
            iPayOrderService.update(payOrder, orderWrapper);
            return BaseResponse.SUCCESS(bool);
        } else {
            return BaseResponse.FAIL("数据为空");
        }
    }

    @Override
    public BaseResponse<FapiaoDetailsVo> getFapiaoResult(FapiaoDetailDTO fapiaoDetailDTO) {
        PayFapiaoDetails payFapiaoDetails = getFapiao(fapiaoDetailDTO);
        if (null != payFapiaoDetails) {
            //返回订单信息
            FapiaoDetailsVo vo = Convert.convert(FapiaoDetailsVo.class, payFapiaoDetails);
            return BaseResponse.SUCCESS(vo);
        } else {
            return BaseResponse.FAIL("发票查询失败");
        }
    }

    @Override
    public BaseResponse<Boolean> operateFapiao(FapiaoOperateDTO fapiaoOperateDTO) {
        FapiaoOperateEnum operateEnum = FapiaoOperateEnum.getItem(fapiaoOperateDTO.getOperate());
        LambdaQueryWrapper<PayFapiaoDetails> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PayFapiaoDetails::getIsShow, HiddenEnum.SHOW.getValue());
        queryWrapper.eq(PayFapiaoDetails::getBizFapiaoNo, fapiaoOperateDTO.getBizFapiaoNo());
        //queryWrapper.eq(PayFapiaoDetails::getFapiaoStatus, FapiaoStatusEnum.WAITING.getValue());
        PayFapiaoDetails payFapiaoDetails = getOne(queryWrapper);
        if (null != payFapiaoDetails) {
            switch (operateEnum) {
                case NO:
                case YES:
                    if(StringUtils.isEmpty(fapiaoOperateDTO.getFapiaoHandler())){
                        throw new AppchaCustomException("开票人不能为空");
                    }
                    if(StringUtils.isEmpty(fapiaoOperateDTO.getMessage())){
                        throw new AppchaCustomException("留言不能为空");
                    }
                    payFapiaoDetails.setFapiaoStatus(operateEnum.getValue() == FapiaoOperateEnum.YES.getValue()? FapiaoStatusEnum.SUCCESS.getValue():FapiaoStatusEnum.FAIL.getValue());
                    payFapiaoDetails.setFapiaoFinishTime(LocalDateTime.now());
                    payFapiaoDetails.setFapiaoHandler(fapiaoOperateDTO.getFapiaoHandler());
                    payFapiaoDetails.setFapiaoMessage(fapiaoOperateDTO.getMessage());
                    break;
                case LOCK:
                    payFapiaoDetails.setFapiaoStatus(FapiaoStatusEnum.START.getValue());
                    break;
                default:
                    return BaseResponse.FAIL("操作类型错误");
            }
            boolean bool = updateById(payFapiaoDetails);
            //更新订单的发票状态
            PayOrder payOrder = PayOrder.builder().fapiaoStatus(payFapiaoDetails.getFapiaoStatus()).build();
            LambdaQueryWrapper<PayOrder> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.in(PayOrder::getBizOrderNo, StrUtil.split(payFapiaoDetails.getBizOrderNos(), ","));
            orderWrapper.ne(PayOrder::getFapiaoStatus, FapiaoStatusEnum.SUCCESS.getValue());
            iPayOrderService.update(payOrder, orderWrapper);
            //==================MQ发送
            JSONObject json = new JSONObject();
            json.set("bizOrderNos",payFapiaoDetails.getBizOrderNos());
            sendMqService.sendStatus(payFapiaoDetails.getUserId(),payFapiaoDetails.getBizFapiaoNo(), StatusPushTypeEnum.FAPIAO,payFapiaoDetails.getFapiaoStatus(),json.toString());
            return BaseResponse.SUCCESS(bool);
        } else {
            return BaseResponse.FAIL("发票查询失败");
        }
    }

    /**
     * 根据用户与发票号与是否显示获取发票详情
     *
     * @param fapiaoDetailDTO
     * @return
     */
    private PayFapiaoDetails getFapiao(FapiaoDetailDTO fapiaoDetailDTO) {
        LambdaQueryWrapper<PayFapiaoDetails> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(fapiaoDetailDTO.getUserId() != null, PayFapiaoDetails::getUserId, fapiaoDetailDTO.getUserId());
        queryWrapper.eq(fapiaoDetailDTO.getIsShow() != null, PayFapiaoDetails::getIsShow, fapiaoDetailDTO.getIsShow());
        queryWrapper.eq(fapiaoDetailDTO.getBizFapiaoNo() != null, PayFapiaoDetails::getBizFapiaoNo, fapiaoDetailDTO.getBizFapiaoNo());
        queryWrapper.like(fapiaoDetailDTO.getBizOrderNo() != null, PayFapiaoDetails::getBizOrderNos, fapiaoDetailDTO.getBizOrderNo());
        PayFapiaoDetails payFapiaoDetails = getOne(queryWrapper);
        return payFapiaoDetails;
    }

    /**
     * 根据订单与用户获取有效未开票或者是失败的订单
     *
     * @param bizNos
     * @param userId
     * @return
     */
    private List<PayOrder> getPayOrder(List<String> bizNos, Long userId) {
        LambdaQueryWrapper<PayOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(PayOrder::getBizOrderNo, bizNos);
        queryWrapper.eq(PayOrder::getIsShow, HiddenEnum.SHOW.getValue());
        queryWrapper.eq(PayOrder::getUserId, userId);
        queryWrapper.eq(PayOrder::getPayStatus, PayStatusEnum.SUCCESS.getValue());
        queryWrapper
            .in(PayOrder::getFapiaoStatus, FapiaoStatusEnum.NOTSTART.getValue(), FapiaoStatusEnum.FAIL.getValue());
        List<PayOrder> list = iPayOrderService.list(queryWrapper);
        return list;
    }
}
