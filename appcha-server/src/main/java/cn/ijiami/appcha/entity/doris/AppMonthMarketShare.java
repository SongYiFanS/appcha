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
@ApiModel(value = "AppMarketShare", description = "应用市场份额月份汇总表")
@TableName("zy_masp_app_month_market_share")
public class AppMonthMarketShare implements Serializable {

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

    @ApiModelProperty("市场份额")
    @JsonProperty("market_share")
    @TableField("market_share")
    private BigDecimal marketShare;

}
