package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月22日 16:58:30
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "FapiaoAddDetailsVo", description = "发票批量申请返回对象")
public class FapiaoAddDetailsVo {

    /**
     * 发票总金额
     */
    @ApiModelProperty("发票总金额")
    private BigDecimal fapiaoMoney;

    /**
     * 发票订单ID集合
     */
    @ApiModelProperty("发票订单ID集合")
    private List<String> bizOrderNos;
}
