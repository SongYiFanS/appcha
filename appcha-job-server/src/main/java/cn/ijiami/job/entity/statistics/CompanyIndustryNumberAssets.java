package cn.ijiami.job.entity.statistics;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

@Data
public class CompanyIndustryNumberAssets {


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


}
