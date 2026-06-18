package cn.ijiami.appcha.entity.statistics;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author syf
 * @date 2026-1-27 9:55
 */

@Data
public class CompanyIndexRepresentativeApp {

    @ApiModelProperty("应用id")
    @JsonProperty("app_id")
    @Field("app_id")
    private String appId;

    @ApiModelProperty("应用类型")
    @JsonProperty("app_type")
    @Field("app_type")
    private String appType;

    @ApiModelProperty("指数类型")
    @JsonProperty("index_type")
    @Field("index_type")
    private String indexType;

}
