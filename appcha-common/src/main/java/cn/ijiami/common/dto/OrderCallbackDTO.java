package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author cyl
 * @title: PayOrderCallbackDTO
 * @projectName pay-parent
 * @description: TODO
 * @date 2023年4月4日 16:13:39
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "OrderCallbackDTO", description = "订单回调参数对象")
public class OrderCallbackDTO implements Serializable {

    /**
     * 支付通道
     */
    @NotNull(message = "支付通道为空")
    @ApiModelProperty("支付通道 1-官方")
    private Integer sdkType;

    /**
     * 支付方式
     */
    @NotNull(message = "支付方式为空")
    @ApiModelProperty("支付方式 1-支付宝,2-微信")
    private Integer payType;

    /**
     * 回掉通知数据
     */
    @NotNull(message = "回掉通知数据为空")
    @ApiModelProperty("回掉通知数据")
    private Object data;
}
