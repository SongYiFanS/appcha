package cn.ijiami.job.entity.es;

import cn.ijiami.job.constant.EsFieldConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "PrivacyAuthEntity", description = "es中隐私检测权限实体类")
public class PrivacyAuthEntity {

	@ApiModelProperty("漏洞类型")
    @JsonProperty(EsFieldConstant.FIELD_ID)
    @Field(EsFieldConstant.FIELD_ID)
    private String id;

    @ApiModelProperty("权限风险等级(1-低 2-中 3-高)")
    @JsonProperty(EsFieldConstant.FIELD_RISK_LEVEL)
    @Field(EsFieldConstant.FIELD_RISK_LEVEL)
    private String riskLevel;

    @ApiModelProperty("权限敏感等级(1-正常 2-敏感)")
    @JsonProperty(EsFieldConstant.FIELD_SENSITIVITY_LEVEL)
    @Field(EsFieldConstant.FIELD_SENSITIVITY_LEVEL)
    private String sensitivityLevel;

    @ApiModelProperty("终端类型(1-Android 2-IOS)")
    @JsonProperty(EsFieldConstant.FIELD_TERM_TYPE)
    @Field(EsFieldConstant.FIELD_TERM_TYPE)
    private String termType;

    @ApiModelProperty("权限名称")
    @JsonProperty(EsFieldConstant.FIELD_NAME)
    @Field(EsFieldConstant.FIELD_NAME)
    private String name;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getSensitivityLevel() {
        return sensitivityLevel;
    }

    public void setSensitivityLevel(String sensitivityLevel) {
        this.sensitivityLevel = sensitivityLevel;
    }

    public String getTermType() {
        return termType;
    }

    public void setTermType(String termType) {
        this.termType = termType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
