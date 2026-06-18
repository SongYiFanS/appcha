package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsFieldConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "BugEntity", description = "es中安全检测漏洞的实体类")
public class BugEntity {

    @JsonProperty(EsFieldConstant.FIELD_ID)
    @Field(EsFieldConstant.FIELD_ID)
    private String id;

    @ApiModelProperty("漏洞类型")
    @JsonProperty(EsFieldConstant.FIELD_ITEM_TYPE)
    @Field(EsFieldConstant.FIELD_ITEM_TYPE)
    private String itemType;

    @ApiModelProperty("漏洞名称")
    @JsonProperty(EsFieldConstant.FIELD_NAME)
    @Field(EsFieldConstant.FIELD_NAME)
    private String name;

    @ApiModelProperty("检测详情")
    @JsonProperty(EsFieldConstant.FIELD_RESULT)
    @Field(EsFieldConstant.FIELD_RESULT)
    private String result;

    @ApiModelProperty("风险等级")
    @JsonProperty(EsFieldConstant.FIELD_RISK_LEVEL)
    @Field(EsFieldConstant.FIELD_RISK_LEVEL)
    private String riskLevel;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }
}
