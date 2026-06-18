package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsFieldConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "CompanyEntity", description = "企业实体类")
public class CompanyEntity {

    @JsonProperty("id")
    @Field("id")
    private String id;

    @JsonProperty("name")
    @Field("name")
    private String name;

    @ApiModelProperty("去除高亮展示包名")
    private String noHightLightName;

    @ApiModelProperty("是否人工清洗(0-否,1-是)")
    @JsonProperty(EsFieldConstant.FIELD_CHANNEL_CLEAN_TYPE)
    @Field(EsFieldConstant.FIELD_CHANNEL_CLEAN_TYPE)
    private String cleanType;


    public String getCleanType() {
        return cleanType;
    }

    public void setCleanType(String cleanType) {
        this.cleanType = cleanType;
    }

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

    public String getNoHightLightName() {
        return noHightLightName;
    }

    public void setNoHightLightName(String noHightLightName) {
        this.noHightLightName = noHightLightName;
    }

    public static void main(String[] args) {
        System.out.println((byte)256);
    }
}
