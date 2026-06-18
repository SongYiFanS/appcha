package cn.ijiami.pay.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Map;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月21日 18:25:47
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayParamDTO<T> implements Serializable {

    /**
     * 支付通道
     */
    @NotNull(message = "支付通道不能为空")
    private Integer sdkType;

    /**
     * 支付sdk版本
     */
    private String paySdkVersion;

    /**
     * 支付渠道
     */
    @NotNull(message = "支付渠道不能为空")
    private Integer payType;

    /**
     * 接口名称
     * {@link}
     */
    @NotNull(message = "接口名称不能为空")
    private String payMethod;

    /**
     * 支付回调地址
     */
    private String payCallbackUrl;

    /**
     * 支付参数
     */
    @NotNull(message = "支付参数不能为空")
    private T data;

    /**
     * 其他参数
     */
    private Map<String, Object> otherParams;
}
