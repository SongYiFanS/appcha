package cn.ijiami.appcha.entity.doris;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "AppMonthUserAddSpeed", description = "应用用户增长速度月份汇总表")
@TableName("zy_masp_app_month_user_add_speed")
public class AppMonthUserAddSpeed implements Serializable {

    @ApiModelProperty(value = "应用id")
    @TableField(value = "id")
    @JsonProperty("id")
    private String id;

    @ApiModelProperty("行业id")
    @JsonProperty("industry_id")
    @TableField("industry_id")
    private String industryId;

    @ApiModelProperty(value = "年份")
    @TableField(value = "year")
    @JsonProperty("year")
    private Integer year;

    @ApiModelProperty(value = "月份")
    @TableField(value = "month")
    @JsonProperty("month")
    private Integer month;

    @ApiModelProperty("用户增长速度")
    @JsonProperty("user_add_speed")
    @TableField("user_add_speed")
    private BigDecimal userAddSpeed;

}
