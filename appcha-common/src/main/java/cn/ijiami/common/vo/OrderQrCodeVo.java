package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ApiModel(value = "OrderQrCodeVo", description = "订单二维码返回对象")
public class OrderQrCodeVo {

    @ApiModelProperty(value = "业务订单")
    private String bizOrderNo;

    @ApiModelProperty(value = "订单二维码")
    private String qrCode;

}
