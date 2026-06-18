package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsFieldConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhaibo
 */
@ApiModel(value = "EvilEntity", description = "es中病毒实体类")
public class EvilEntity implements Serializable {

    @ApiModelProperty("主键id")
    @JsonProperty(EsFieldConstant.FIELD_ID)
    @Field(EsFieldConstant.FIELD_ID)
    private String id;

    @ApiModelProperty("病毒名称")
    @JsonProperty(EsFieldConstant.FIELD_NAME)
    @Field(EsFieldConstant.FIELD_NAME)
    private String name;

    @ApiModelProperty("病毒风险类别")
    @JsonProperty(EsFieldConstant.FIELD_VIRUS_RISK_CLASS)
    @Field(EsFieldConstant.FIELD_VIRUS_RISK_CLASS)
    private List<String> virusRiskClass;

    @ApiModelProperty("病毒风险等级")
    @JsonProperty(EsFieldConstant.FIELD_VIRUS_RISK_LEVEL)
    @Field(EsFieldConstant.FIELD_VIRUS_RISK_LEVEL)
    private String virusRiskLevel;

    @ApiModelProperty("病毒描述")
    private String description;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getVirusRiskClass() {
        return virusRiskClass;
    }

    public void setVirusRiskClass(List<String> virusRiskClass) {
        this.virusRiskClass = virusRiskClass;
    }

    public String getVirusRiskLevel() {
        return virusRiskLevel;
    }

    public void setVirusRiskLevel(String virusRiskLevel) {
        this.virusRiskLevel = virusRiskLevel;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
