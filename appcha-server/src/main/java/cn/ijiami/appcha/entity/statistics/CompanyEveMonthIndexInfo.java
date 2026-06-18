package cn.ijiami.appcha.entity.statistics;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

@Data
public class CompanyEveMonthIndexInfo {

    @ApiModelProperty("企业数字影响力-每月企业曝光")
    @JsonProperty("eve_month_company_exposure")
    @Field("eve_month_company_exposure")
    private Long eveMonthCompanyExposure;

    @ApiModelProperty("企业数字影响力-每月企业口碑")
    @JsonProperty("eve_month_reputation_score")
    @Field("eve_month_reputation_score")
    private Double eveMonthReputationScore;

    @ApiModelProperty("月份")
    @JsonProperty("month")
    @Field("month")
    private Integer month;

}
