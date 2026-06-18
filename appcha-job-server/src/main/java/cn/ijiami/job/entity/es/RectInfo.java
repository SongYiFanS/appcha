package cn.ijiami.job.entity.es;

import cn.ijiami.job.constant.EsFieldConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@Data
@ApiModel(value = "RectInfo", description = "es中整改信息实体类")
public class RectInfo {

    @ApiModelProperty("用户id")
    @JsonProperty(EsFieldConstant.FIELD_ID)
    @Field(EsFieldConstant.FIELD_ID)
    private String id;

    @ApiModelProperty("监测类型")
    @JsonProperty(EsFieldConstant.FIELD_RECT_TYPE)
    @Field(EsFieldConstant.FIELD_RECT_TYPE)
    private String rectType;
}
