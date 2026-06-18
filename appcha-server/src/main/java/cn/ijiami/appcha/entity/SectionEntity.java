package cn.ijiami.appcha.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

import java.util.List;

/**
 * @author syf
 * @date 2025-11-4 15:22
 */

@Data
@ApiModel(value = "SectionEntity", description = "es中板块列表实体类")
public class SectionEntity {

    @ApiModelProperty("板块id")
    @JsonProperty("section_id")
    @Field("section_id")
    private Integer sectionId;

    @ApiModelProperty("审核状态（0：拒绝，1：通过）")
    @JsonProperty("status")
    @Field("status")
    private String status;

    @ApiModelProperty("板块包含关键字")
    @JsonProperty("section_keyword")
    @Field("section_keyword")
    private List<String> sectionKeyword;

}
