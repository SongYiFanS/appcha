package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * ios vip规则返回对象
 * @author dzy
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "IosVipRulesVo", description = "ios vip规则对象VO")
public class IosVipRulesVo implements Serializable {

    /**
     * 业务主键
     */
    @ApiModelProperty(value = "主键id")
    private String id;

    /**
     * vip名称
     */
    @ApiModelProperty(value = "vip名称")
    private String vipName;

    /**
     * vip年份
     */
    @ApiModelProperty(value = "vip年份")
    private Integer VipYear;

    /**
     * vip时长
     */
    @ApiModelProperty(value = "时长")
    private Integer duration;

    /**
     * vip年份
     */
    @ApiModelProperty(value = "vip月份")
    private Integer vipMonth;

    /**
     * vip金额
     */
    @ApiModelProperty(value = "vip金额")
    private BigDecimal vipAmount;

    /**
     * vip折扣金额
     */
    @ApiModelProperty(value = "vip折扣金额")
    private BigDecimal discountAmount;

    /**
     * vip每天金额
     */
    @ApiModelProperty(value = "vip每天金额")
    private Float vipDayAmount;

    /**
     * vip 等级
     */
    @ApiModelProperty(value = "vip等级")
    private Integer vipLevel;

    /**
     * vip权益
     */
    @ApiModelProperty(value = "vip权益")
    private String vipAuthority;

    /**
     * vip权益介绍
     */
    @ApiModelProperty(value = "vip权益介绍")
    private String vipIntroduction;
}
