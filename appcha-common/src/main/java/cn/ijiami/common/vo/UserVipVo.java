package cn.ijiami.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户vip返回对象
 * @author dzy
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "UserVipVo", description = "用户vip对象VO")
public class UserVipVo implements Serializable {

    @ApiModelProperty(value = "vip id")
    private Long id;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    /**
     * 用户vip有效剩余天
     */
    @ApiModelProperty(value = "用户vip有效剩余天")
    private Long vipEffectDay;


    /**
     * 用户vip有效剩余月
     */
    @ApiModelProperty(value = "用户vip有效剩余月")
    private Integer vipEffectMonth;


    /**
     * 用户vip有效截止时间
     */
    @ApiModelProperty(value = "截止有效截止时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime vipEffectTime;


    /**
     * 用户累计消费金额，单位元
     */
    @ApiModelProperty(value = "用户累计消费金额，单位元")
    private BigDecimal totalAmount;


    /**
     * 用户vip等级
     */
    @ApiModelProperty(value = "用户vip等级")
    private Integer vipLevel;


    /**
     * 用户累计充值次数
     */
    @ApiModelProperty(value = "用户累计充值次数")
    private Integer timesSize;

    @ApiModelProperty(value = "状态")
    private Integer status;

    @ApiModelProperty(value = "添加人")
    private String createdBy;

    @ApiModelProperty(value = "添加时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    @ApiModelProperty(value = "修改人")
    private String updatedBy;

    @ApiModelProperty(value = "修改时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

}
