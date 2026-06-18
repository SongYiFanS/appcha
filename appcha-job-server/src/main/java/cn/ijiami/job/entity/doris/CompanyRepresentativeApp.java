package cn.ijiami.job.entity.doris;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author syf
 * @date 2025-12-23 15:43
 */

@Data
@ApiModel(value = "CompanyRepresentativeApp", description = "企业代表性应用关联表")
@TableName("zy_masp_company_representative_app")
public class CompanyRepresentativeApp {

    @ApiModelProperty(value = "企业id")
    @TableField(value = "id")
    @JsonProperty("id")
    private String id;

    @ApiModelProperty(value = "代表性应用id")
    @TableField(value = "app_id")
    @JsonProperty("app_id")
    private String appId;

    @ApiModelProperty(value = "代表性应用名称")
    @TableField(value = "app_name")
    @JsonProperty("app_name")
    private String appName;

    @ApiModelProperty(value = "指数分类")
    @TableField(value = "index_type")
    @JsonProperty("index_type")
    private Integer indexType;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime createTime;

}
