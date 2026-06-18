package cn.ijiami.job.entity.es;

import org.springframework.data.elasticsearch.annotations.Field;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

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

    public static void main(String[] args) {
        System.out.println((byte)256);
    }
}
