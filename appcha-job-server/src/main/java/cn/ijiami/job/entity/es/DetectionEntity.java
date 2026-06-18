package cn.ijiami.job.entity.es;

import cn.ijiami.job.constant.EsAppPackageInfoConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

import java.util.List;

/**
 * @author zhaibo
 */
@ApiModel(value = "DetectionEntity", description = "es中检测实体类")
@Data
public class DetectionEntity {

    @ApiModelProperty("文件命中位置")
    @JsonProperty(EsAppPackageInfoConstant.FIELD_FILE_INDEX)
    @Field(EsAppPackageInfoConstant.FIELD_FILE_INDEX)
    private List<String> fileIndex;

    @ApiModelProperty("命中次数")
    @JsonProperty(EsAppPackageInfoConstant.FIELD_SHOOTING_COUNT)
    @Field(EsAppPackageInfoConstant.FIELD_SHOOTING_COUNT)
    private Integer shootingCount;

    @ApiModelProperty("检测类型 1：动态监测 2：静态检测 3：动态+静态")
    @JsonProperty(EsAppPackageInfoConstant.FIELD_DETECTION_TYPE)
    @Field(EsAppPackageInfoConstant.FIELD_DETECTION_TYPE)
    private Integer detectionType;

    @ApiModelProperty("检测类时间")
    @JsonProperty(EsAppPackageInfoConstant.FIELD_DETECTION_TIME)
    @Field(EsAppPackageInfoConstant.FIELD_DETECTION_TIME)
    private String detectionTime;

    @ApiModelProperty("检测标识")
    @JsonProperty(EsAppPackageInfoConstant.FIELD_DETECTION_TAG)
    @Field(EsAppPackageInfoConstant.FIELD_DETECTION_TAG)
    private String detectionTag;

    @ApiModelProperty("检测耗时")
    @JsonProperty(EsAppPackageInfoConstant.FIELD_USE_TIME)
    @Field(EsAppPackageInfoConstant.FIELD_USE_TIME)
    private String useTime;
}
