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
@ApiModel(value = "AppMonthNumberAssetsLifetime", description = "应用数字资产生存力月份汇总表")
@TableName("zy_masp_app_month_number_assets_lifetime")
public class AppMonthNumberAssetsLifetime implements Serializable {

    @ApiModelProperty(value = "应用id")
    @TableField(value = "id")
    @JsonProperty("id")
    private String id;

    @ApiModelProperty(value = "行业id")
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

    @ApiModelProperty(value = "数字资产生存力")
    @JsonProperty("number_assets_lifetime")
    @TableField("number_assets_lifetime")
    private BigDecimal numberAssetsLifetime;

    @ApiModelProperty(value = "应用类型")
    @JsonProperty("app_type")
    @TableField("app_type")
    private String appType;

}
