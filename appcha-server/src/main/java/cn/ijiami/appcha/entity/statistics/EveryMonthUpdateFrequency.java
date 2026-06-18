package cn.ijiami.appcha.entity.statistics;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

import java.util.Objects;

@Data
public class EveryMonthUpdateFrequency {

    @ApiModelProperty("app每月更新频数")
    @JsonProperty("number_assets_every_month_update_frequency")
    @Field("number_assets_every_month_update_frequency")
    private Double numberAssetsEveryMonthUpdateFrequency;


    @ApiModelProperty("月份")
    @JsonProperty("month")
    @Field("month")
    private Integer month;

    public Double getNumberAssetsEveryMonthUpdateFrequency() {
        return Objects.isNull(this.numberAssetsEveryMonthUpdateFrequency) ? 0.0 : this.numberAssetsEveryMonthUpdateFrequency;
    }
}
