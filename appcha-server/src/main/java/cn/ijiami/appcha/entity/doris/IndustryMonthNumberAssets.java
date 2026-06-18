package cn.ijiami.appcha.entity.doris;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

@Data
@ApiModel(value = "IndustryMonthNumberAssets", description = "行业数字资产月度表")
@TableName("industry_month_number_assets")
public class IndustryMonthNumberAssets {

    @ApiModelProperty("行业id")
    @JsonProperty("industry_id")
    @TableField("industry_id")
    private String industryId;

    @ApiModelProperty(value = "行业名称")
    @JsonProperty("industry_name")
    @TableField("industry_name")
    private String industryName;

    @ApiModelProperty(value = "应用类型")
    @JsonProperty("app_type")
    @TableField("app_type")
    private String appType;

    @ApiModelProperty(value = "行业数字资产数")
    @TableField(value = "industry_assets_count")
    @JsonProperty("industry_assets_count")
    private Integer industryAssetsCount;

    @ApiModelProperty("行业下企业数量")
    @TableField(value = "industry_company_count")
    @JsonProperty("industry_company_count")
    private Integer industryCompanyCount;


    @ApiModelProperty("行业下载量")
    @TableField(value = "industry_download_count")
    @JsonProperty("industry_download_count")
    private Long industryDownloadCount;

    @ApiModelProperty("行业搜索数")
    @TableField(value = "industry_search_count")
    @JsonProperty("industry_search_count")
    private Long industrySearchCount;

    @ApiModelProperty(value = "行业热度分数")
    @TableField(value = "industry_hot_score")
    @JsonProperty("industry_hot_score")
    private Double industryHotScore;

    @ApiModelProperty(value = "行业热度排名")
    @TableField(value = "industry_hot_ranking")
    @JsonProperty("industry_hot_ranking")
    private Integer industryHotRanking;

    @ApiModelProperty(value = "是否行业应用生命力已轮询完 0 否 1 是")
    @TableField(value = "is_industry_success")
    @JsonProperty("is_industry_success")
    private Integer isIndustrySuccess;

    @ApiModelProperty(value = "年份")
    @TableField(value = "year")
    @JsonProperty("year")
    private Integer year;

    @ApiModelProperty(value = "月份")
    @TableField(value = "month")
    @JsonProperty("month")
    private Integer month;
}
