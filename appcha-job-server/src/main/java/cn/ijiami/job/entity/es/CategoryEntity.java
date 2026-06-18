package cn.ijiami.job.entity.es;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author syf
 * @date 2025-9-22 14:31
 */

@ApiModel(value = "CategoryEntity", description = "es中功能分类")
@Data
public class CategoryEntity {

    @ApiModelProperty("功能类型ID")
    @JsonProperty("id")
    @Field("id")
    private String id;

    @ApiModelProperty("功能类型名称")
    @JsonProperty("name")
    @Field("name")
    private String name;

    @ApiModelProperty("功能类型清理规则ID")
    @JsonProperty("clean_rule_id")
    @Field("cleanRuleId")
    private String cleanRuleId;

}
