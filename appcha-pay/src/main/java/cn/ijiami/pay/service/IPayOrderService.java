package cn.ijiami.pay.service;

import cn.ijiami.common.dto.*;
import cn.ijiami.common.vo.*;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.pay.entity.PayOrder;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author cyl
 * @since 2023-03-20
 */
public interface IPayOrderService extends IService<PayOrder> {

    /**
     * 添加订单
     * @param orderAddDTO
     * @return
     */
    BaseResponse<OrderAddVo> saveOrder(OrderAddDTO orderAddDTO);


    /**
     * 三方通联支付
     * @return
     */
    TreeMap<String,String> thirdPartyPay(ThirdPartyPayOrderDTO thirdPartyPayOrderDTO) throws Exception;


    /**
     * 官方支付
     * @param thirdPartyPayOrderDTO
     * @return
     * @throws Exception
     */
    Object officialPay(ThirdPartyPayOrderDTO thirdPartyPayOrderDTO) throws Exception;


    /**
     * 小程序支付
     * @param miniPayOrderDTO
     * @return
     * @throws Exception
     */
    Object miniPay(MiniPayOrderDTO miniPayOrderDTO) throws Exception;


    /**
     * 苹果内购
     * @param applePayDTO
     * @return
     */
    BaseResponse<String> applePay(ApplePayDTO applePayDTO);

    /**
     * 二维码支付
     * @param orderPayDTO
     * @return
     */
    BaseResponse<OrderQrCodeVo> qrCodePay(OrderPayDTO orderPayDTO);

    /**
     * 获取支付的订单
     * @param bizOrderNo
     * @return
     */
    BaseResponse<PayOrderVo> getPayResult(String bizOrderNo);


    /**
     * 获取支付成功的订单
     * @param transactionId
     * @return
     */
    BaseResponse<PayOrderVo> getPaySuccessOrder(String transactionId);
    /**
     * 获取ios支付的订单
     * @param bizOrderNo
     * @return
     */
    BaseResponse<PayOrderVo> getIosPayResult(String bizOrderNo);

    /**
     * 隐藏订单
     * @param batchDTO
     * @return
     */
    BaseResponse<Boolean> hiddenOrder(BatchDTO batchDTO);

    /**
     * 更新订单状态
     * @param payOrderVo
     * @return
     */
    BaseResponse<Boolean> updateOrderStatus(PayOrderVo payOrderVo);

    /**
     * 订单分页列表查询
     * @param orderListDTO
     * @return
     */
    BaseResponse<CommonPageInfo<OrderListVo>> orderPageList(OrderListDTO orderListDTO, Long userId, Integer isShow);


    /**
     * 订单列表
     * @param userId
     * @return
     */
    List<OrderListVo> orderList(Long userId);


    /**
     * 订单分页列表查询
     * @param orderListDTO
     * @return
     */
    BaseResponse<List<OrderListVo>> exportOrderList(OrderListDTO orderListDTO, Long userId, Integer isShow);

    /**
     * 获取订单详情
     * @param bizOrderNo
     * @return
     */
    BaseResponse<OrderDetailVo> getOrderResult(String bizOrderNo);

    /**
     * 刷新订单并通知
     * @param orderPayDTO
     * @return
     */
    BaseResponse<Boolean> refreshPayStatus(OrderPayDTO orderPayDTO);

    /**
     * 支付回调并通知
     * @param orderCallbackDTO
     * @return
     */
    BaseResponse<Map<String,String>> updateCallback(OrderCallbackDTO orderCallbackDTO);


    /**
     * 支付回调并通知
     * @param orderCallbackDTO
     * @return
     */
    BaseResponse<Map<String,String>> appPayCallback(OrderCallbackDTO orderCallbackDTO);

}
