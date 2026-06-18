package cn.ijiami.appcha.entity.statistics;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

@Data
public class CompanyAppIndustryEntity {

    @ApiModelProperty("行业id")
    @JsonProperty("industry_id")
    @Field("industry_id")
    private String industryId;

    @ApiModelProperty("行业名称")
    @JsonProperty("industry_name")
    @Field("industry_name")
    private String industryName;

    @ApiModelProperty("应用类型")
    @JsonProperty("app_type")
    @Field("app_type")
    private String appType;

    @ApiModelProperty("资产数")
    @JsonProperty("assets_count")
    @Field("assets_count")
    private Integer assetsCount;

    @ApiModelProperty("月份")
    @JsonProperty("month")
    @Field("month")
    private Integer month;

    @ApiModelProperty("去重名称资产数")
    @JsonProperty("distinct_name_assets_count")
    @Field("distinct_name_assets_count")
    private Integer distinctNameAssetsCount;

}
