package cn.ijiami.appcha.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

import java.util.List;

@Data
public class EsCompanyAppName {

    /**
     * 隐私政策地址
     */
    @JsonProperty("app_type")
    @Field("app_type")
    private String appType;

    /**
     *
     */
    @JsonProperty("name")
    @Field("name")
    private List<String> name;

}
