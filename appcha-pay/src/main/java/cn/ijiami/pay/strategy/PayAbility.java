package cn.ijiami.pay.strategy;


import cn.ijiami.pay.dto.PayParamDTO;

/**
 * @author cyl
 * @title: PayAbility
 * @projectName
 * @description: 基本的支付能力
 * @date 2023年3月21日 19:02:50
 */
public interface PayAbility {

    /**
     * 　 @description: 订单二维码支付
     * 　 @param payParamDTO
     * 　 @author cyl
     * 　 @date 2023年3月22日 09:49:02
     */
    <T, E> E orderQrcodePay(PayParamDTO<T> payParamDTO) throws Exception;

    /**
     * 　 @description: 订单查询
     * 　 @param payParamDTO
     * 　 @author cyl
     * 　 @date 2023年3月22日 09:49:02
     */
    <T, E> E orderQuery(PayParamDTO<T> payParamDTO) throws Exception;

    /**
     * 　 @description: 关闭订单
     * 　 @param payParamDTO
     * 　 @author cyl
     * 　 @date 2023年3月22日 09:49:02
     */
    <T, E> E orderClosePay(PayParamDTO<T> payParamDTO) throws Exception;

    /**
     * 　 @description: 订单退款
     * 　 @param payParamDTO
     * 　 @author cyl
     * 　 @date 2023年3月22日 09:49:02
     */
    <T, E> E orderRefund(PayParamDTO<T> payParamDTO) throws Exception;

    /**
     * 　 @description: 订单退款查询
     * 　 @param payParamDTO
     * 　 @author cyl
     * 　 @date 2023年3月22日 09:49:02
     */
    <T, E> E orderRefundQuery(PayParamDTO<T> payParamDTO) throws Exception;

    /**
     * 　 @description: 回调通知验签
     * 　 @param payParamDTO
     * 　 @author cyl
     * 　 @date 2023年3月22日 09:49:02
     */
    <T, E> E callbackValidSignature(PayParamDTO<T> payParamDTO) throws Exception;

    /**
     * app回调通知验签
     * @param payParamDTO
     * @param <T>
     * @param <E>
     * @return
     * @throws Exception
     */
    <T, E> E appCallbackValidSignature(PayParamDTO<T> payParamDTO) throws Exception;
}
