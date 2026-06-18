package cn.ijiami.pay.strategy.pojo.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月22日 14:53:22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClosePayResult {

    /**
     * 是否关闭 ： true 关闭 ，false 失败
     */
    private boolean close;

    /**
     * 自身业务订单
     */
    private String bizOrderNo;

}
