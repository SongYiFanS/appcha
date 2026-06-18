package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商品配置子参数
 * @author penghairong
 * @data 2023-05-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "ChargeNumber", description = "商品配置子参数")
public class ChargeNumber {

    @ApiModelProperty(value = "使用时长（月）分为1个月；6个月；12个月")
    private Integer useMonth;

//    @ApiModelProperty(value = "是否首单(true:首单；false：非首单)")
//    private Boolean ifFirstOrder;

    @ApiModelProperty(value = "是否打折(true:打折；false：不打折)")
    private Boolean ifDiscount;

    @ApiModelProperty(value = "折扣值(如8.8折时，填88，折扣范围为10~100)")
    private Integer discountNumber;

}
