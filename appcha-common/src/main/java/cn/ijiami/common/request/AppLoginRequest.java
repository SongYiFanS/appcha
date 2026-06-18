package cn.ijiami.common.request;

import cn.ijiami.common.enums.LoginType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 手机号登录
 */
@Data
public class AppLoginRequest {

    @ApiModelProperty(value = "手机号")
    private String mobile;

    /**
     * 登录方式
     */
    @ApiModelProperty(value = "登录方式：1-手机号登录 2-短信登录")
    private LoginType loginType;

    /**
     * 密码
     */
    @ApiModelProperty(value = "密码")
    private String password;

    /**
     * 短信验证码
     */
    @ApiModelProperty(value = "短信验证码")
    private String smsCode;

    /**
     * 来源
     */
    @ApiModelProperty(value = "来源")
    private String source;

    /**
     * 老用户id
     */
    @ApiModelProperty(value = "老用户id")
    private String oldUserId;

    /**
     * 百度请求参数
     */
    @ApiModelProperty(value = "百度请求参数")
    private String referer;
    @ApiModelProperty(value = "uniApp Cid")
    private String cid;
    /**
     * 手机品牌
     */
    private String phoneBrand;
    /**
     * 手机型号
     */
    private String phoneModel;
    /**
     *设备ID
     */
    private String deviceId;
}
