package cn.ijiami.user.entity;

import cn.ijiami.auth.entity.DbEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("user_vip")
@ApiModel(value="用户的vip信息", description="用户的vip信息")
public class UserVip extends DbEntity implements Serializable {

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 用户vip有效剩余天
     */
    @ApiModelProperty(value = "用户vip有效剩余天")
    @TableField(value = "vip_effect_day")
    private Long vipEffectDay;


    /**
     * 用户vip有效剩余月
     */
    @ApiModelProperty(value = "用户vip有效剩余月")
    @TableField(value = "vip_effect_month")
    private Integer vipEffectMonth;


    /**
     * 用户vip有效截止时间
     */
    @ApiModelProperty(value = "截止有效截止时间")
    @TableField("vip_effect_time")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime vipEffectTime;


    /**
     * 用户累计消费金额，单位元
     */
    @ApiModelProperty(value = "用户累计消费金额，单位元")
    @TableField(value = "total_amount")
    private BigDecimal totalAmount;


    /**
     * 用户vip等级
     */
    @ApiModelProperty(value = "用户vip等级")
    @TableField(value = "vip_level")
    private Integer vipLevel;


    /**
     * 用户累计充值次数
     */
    @ApiModelProperty(value = "用户累计充值次数")
    @TableField(value = "times_size")
    private Integer timesSize;

    /**
     * 状态 1：正常；2-已删除
     */
    @ApiModelProperty(value = "状态 1：正常；2-已删除")
    @TableField("status")
    private Integer status;


    @ApiModelProperty(value = "领取vip类型")
    @TableField("type")
    private Integer type;

}
