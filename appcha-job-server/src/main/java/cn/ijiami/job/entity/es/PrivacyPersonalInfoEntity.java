package cn.ijiami.job.entity.es;

import cn.ijiami.job.constant.EsPrivaryDetectionConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "PrivacyPersonalInfoEntity", description = "es中隐私检测个人信息实体类")
public class PrivacyPersonalInfoEntity {

    @ApiModelProperty("类型id")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_TYPE_ID)
    @Field(EsPrivaryDetectionConstant.FIELD_TYPE_ID)
    private String typeId;

    @ApiModelProperty("个人信息")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_NAME)
    @Field(EsPrivaryDetectionConstant.FIELD_NAME)
    private String name;

    public String getTypeId() {
        return typeId;
    }

    public void setTypeId(String typeId) {
        this.typeId = typeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
