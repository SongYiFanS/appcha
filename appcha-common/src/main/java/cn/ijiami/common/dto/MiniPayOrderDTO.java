package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "MiniPayOrderDTO", description = "小程序支付dto")
public class MiniPayOrderDTO {

    /**
     * 商品名称
     * 必填
     */
    @NotNull(message = "商品id")
    @ApiModelProperty("商品id")
    private Integer productId;

    @NotNull(message = "支付类型 1 二维码ZFB,2 二维码WX, 3 通联支付宝 4 通联微信 5 官方支付宝 6 官方微信 7 ios内购 8miniZFB 9miniWX")
    @ApiModelProperty("支付类型")
    private Integer payType;

    @NotNull(message= "小程序的code")
    @ApiModelProperty("wx的code")
    private String code;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("小程序登录openid")
    private String openId;
}

