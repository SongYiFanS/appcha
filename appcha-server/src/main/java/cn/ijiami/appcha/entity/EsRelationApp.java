package cn.ijiami.appcha.entity;


import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhangheng
 */
@ApiModel(value = "EsRelationApp", description = "es中投诉、警情关联APP实体类")
@Data
public class EsRelationApp {

	@ApiModelProperty("应用类型")
    @JsonProperty("app_type")
    @Field("app_type")
	private String appType;

	@ApiModelProperty("应用id")
    @JsonProperty("app_id")
    @Field("app_id")
	private String appId;
}
