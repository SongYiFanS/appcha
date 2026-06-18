package cn.ijiami.appcha.entity.statistics;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

/**
 * @author dzy
 */
@Data
public class VersionSafeRisk {

	@ApiModelProperty("安全风险个数")
    @JsonProperty("safe_risk_count")
    @Field("safe_risk_count")
    private Integer safeRiskCount;


    @ApiModelProperty("版本 1:历史版本Ⅲ 2:历史版本Ⅱ 3:历史版本Ⅰ  4: 较新版本 5：次新版本 6:最新版本")
    @JsonProperty("version_logo")
    @Field("version_logo")
    private Integer versionLogo;


}
