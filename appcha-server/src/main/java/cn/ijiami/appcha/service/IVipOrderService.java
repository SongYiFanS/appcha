package cn.ijiami.appcha.service;

import cn.ijiami.appcha.response.OrderPayDetail;
import cn.ijiami.common.dto.UserVipDTO;
import cn.ijiami.common.vo.OrderAddVo;
import cn.ijiami.framework.common.response.BaseResponse;

/**
 * vip订单Service
 * @author dzy
 */
public interface IVipOrderService {

    /**
     * 下单接口
     * @param
     * @return
     */
    BaseResponse<OrderAddVo> create(UserVipDTO userVipDTO);


    /**
     * 支付状态查询
     * @param bizOrderNo
     * @return
     */
    BaseResponse<OrderPayDetail> queryStatus(String bizOrderNo);
}
