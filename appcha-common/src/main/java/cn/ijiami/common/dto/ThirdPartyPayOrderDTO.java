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
 * @author dzy
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "ThirdPartyPayOrderDTO", description = "三方支付dto")
public class ThirdPartyPayOrderDTO implements Serializable {


    /**
     * 商品名称
     * 必填
     */
    @NotNull(message = "商品id")
    @ApiModelProperty("商品id")
    private Integer productId;

    @NotNull(message = "支付类型 1 二维码ZFB,2 二维码WX, 3 通联支付宝 4 通联微信 5 官方支付宝 6 官方微信 ")
    @ApiModelProperty("支付类型")
    private Integer payType;

    @ApiModelProperty("用户id")
    private Long userId;
}
