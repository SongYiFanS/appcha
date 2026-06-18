package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author dzy
 * 苹果支付dto
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "ApplePayDTO", description = "苹果支付dto")
public class ApplePayDTO implements Serializable {

    @ApiModelProperty("交易订单号")
    private String transactionId;

    @ApiModelProperty("用户id")
    private Long userId;


}
