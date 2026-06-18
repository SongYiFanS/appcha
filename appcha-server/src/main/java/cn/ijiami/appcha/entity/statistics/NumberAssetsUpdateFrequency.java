package cn.ijiami.appcha.entity.statistics;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

import java.io.Serializable;
import java.util.List;

@Data
public class NumberAssetsUpdateFrequency implements Serializable {

    @ApiModelProperty("app半年更新频数")
    @JsonProperty("number_assets_half_year_update_frequency")
    @Field("number_assets_half_year_update_frequency")
    private Double numberAssetsHalfYearUpdateFrequency;

    @ApiModelProperty("app每月更新频数")
    @JsonProperty("every_month_update_frequency")
    @Field("every_month_update_frequency")
    private List<EveryMonthUpdateFrequency> everyMonthUpdateFrequencyList;

}
