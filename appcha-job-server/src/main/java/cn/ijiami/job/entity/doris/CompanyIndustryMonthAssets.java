package cn.ijiami.job.entity.doris;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "CompanyIndustryMonthAssets", description = "企业行业下每个月资产")
@TableName("company_industry_month_assets")
public class CompanyIndustryMonthAssets {

    @ApiModelProperty(value = "企业id")
    @TableField(value = "id")
    @JsonProperty("id")
    private String id;

    @ApiModelProperty(value = "行业id")
    @TableField(value = "industry_id")
    @JsonProperty("industry_id")
    private String industryId;

    @ApiModelProperty(value = "行业名称")
    @TableField(value = "industry_name")
    @JsonProperty("industry_name")
    private String industryName;

    @ApiModelProperty(value = "应用类型")
    @TableField(value = "app_type")
    @JsonProperty("app_type")
    private String appType;

    @ApiModelProperty(value = "年份")
    @TableField(value = "year")
    @JsonProperty("year")
    private Integer year;

    @ApiModelProperty(value = "月份")
    @TableField(value = "month")
    @JsonProperty("month")
    private Integer month;

    @ApiModelProperty(value = "资产数")
    @TableField(value = "assets_count")
    @JsonProperty("assets_count")
    private Integer assetsCount;

    @ApiModelProperty("去重名称资产数")
    @JsonProperty("distinct_name_assets_count")
    @TableField("distinct_name_assets_count")
    private Integer distinctNameAssetsCount;
}
