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
public class SafeRisk {

	@ApiModelProperty("安全风险个数")
    @JsonProperty("safe_risk_count")
    @Field("safe_risk_count")
    private Integer safeRiskCount;

    @ApiModelProperty("app的6个月负面评论实体")
    @JsonProperty("version_safe_risk")
    @Field(value = "version_safe_risk", type = FieldType.Nested)
    private List<VersionSafeRisk> versionSafeRiskList;
}
