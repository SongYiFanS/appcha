package cn.ijiami.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("vip_rules")
@ApiModel(value="vip规则对象", description="vip规则信息")
public class VipRules implements Serializable {

    /**
     * 业务主键
     */
    @ApiModelProperty(value = "自增ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * vip名称
     */
    @ApiModelProperty(value = "vip名称")
    @TableField(value = "vip_name")
    private String vipName;

    /**
     * vip年份
     */
    @ApiModelProperty(value = "vip年份")
    @TableField(value = "vip_year")
    private Integer VipYear;

    /**
     * vip年份
     */
    @ApiModelProperty(value = "vip月份")
    @TableField(value = "vip_month")
    private Integer vipMonth;

    /**
     * vip金额
     */
    @ApiModelProperty(value = "vip金额")
    @TableField(value = "vip_amount")
    private BigDecimal vipAmount;

    /**
     * 折扣金额
     */
    @ApiModelProperty(value = "折扣金额")
    @TableField(value = "discount_amount")
    private BigDecimal discountAmount;

    /**
     * vip每天金额
     */
    @ApiModelProperty(value = "vip每天金额")
    @TableField(value = "vip_day_amount")
    private Float vipDayAmount;

    /**
     * vip 等级
     */
    @ApiModelProperty(value = "vip等级")
    @TableField(value = "vip_level")
    private Integer vipLevel;

    /**
     * vip权益
     */
    @ApiModelProperty(value = "vip权益")
    @TableField(value = "vip_authority")
    private String vipAuthority;

    /**
     * vip权益介绍
     */
    @ApiModelProperty(value = "vip权益介绍")
    @TableField(value = "vip_introduction")
    private String vipIntroduction;
}
