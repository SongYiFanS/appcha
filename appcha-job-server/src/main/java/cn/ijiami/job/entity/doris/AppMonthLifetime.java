package cn.ijiami.job.entity.doris;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

@Data
@ApiModel(value = "AppMonthLifetime", description = "应用月度存活时间表")
@TableName("zy_masp_app_month_lifetime")
public class AppMonthLifetime {

    @ApiModelProperty(value = "应用id")
    @TableField(value = "id")
    @JsonProperty("id")
    private String id;

    @ApiModelProperty(value = "年份")
    @TableField(value = "year")
    @JsonProperty("year")
    private Integer year;

    @ApiModelProperty(value = "月份")
    @TableField(value = "month")
    @JsonProperty("month")
    private Integer month;

    @ApiModelProperty("app寿命")
    @JsonProperty("number_assets_lifetime")
    @TableField("number_assets_lifetime")
    private Integer numberAssetsLifetime;

    @ApiModelProperty("行业id")
    @JsonProperty("industry_id")
    @TableField("industry_id")
    private String industryId;

    @ApiModelProperty(value = "应用类型")
    @JsonProperty("app_type")
    @TableField("app_type")
    private String appType;
}
