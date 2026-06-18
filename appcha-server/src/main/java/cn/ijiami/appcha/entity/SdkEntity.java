package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsFieldConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "SdkEntity", description = "es中安全检测sdk实体类")
public class SdkEntity {

	@ApiModelProperty("主键")
    @JsonProperty(EsFieldConstant.FIELD_ID)
    @Field(EsFieldConstant.FIELD_ID)
    private String id;

    @ApiModelProperty("sdk名称")
    @JsonProperty(EsFieldConstant.FIELD_NAME)
    @Field(EsFieldConstant.FIELD_NAME)
    private String name;

    @ApiModelProperty("包名")
    @JsonProperty(EsFieldConstant.FIELD_PACKAGE_NAME)
    @Field(EsFieldConstant.FIELD_PACKAGE_NAME)
    private String packageName;

    @ApiModelProperty("sdk类型")
    @JsonProperty(EsFieldConstant.FIELD_SDK_TYPE)
    @Field(EsFieldConstant.FIELD_SDK_TYPE)
    private String sdkType;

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

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public String getSdkType() {
        return sdkType;
    }

    public void setSdkType(String sdkType) {
        this.sdkType = sdkType;
    }
}
