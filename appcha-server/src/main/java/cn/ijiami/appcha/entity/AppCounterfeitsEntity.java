package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsAppInfoConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @Author: lijia
 * @Description: 应用仿冒实体
 * @Date: 2021/5/6 17:43
 * @Version: 1.0
 */
@Data
@ApiModel(value = "AppCounterfeitsEntity", description = "es中app的仿冒列表实体类")
public class AppCounterfeitsEntity {

    @ApiModelProperty("应用id")
    @JsonProperty(EsAppInfoConstant.FIELD_ID)
    @Field(EsAppInfoConstant.FIELD_ID)
    private String id;

    @ApiModelProperty("仿冒类型")
    @JsonProperty(EsAppInfoConstant.FIELD_COUNTERFEITS_TYPE)
    @Field(EsAppInfoConstant.FIELD_COUNTERFEITS_TYPE)
    private String counterfeitsType;

    @ApiModelProperty("是否风险监测平台")
    @JsonProperty("is_risk_monitor_platform")
    @Field("is_risk_monitor_platform")
    private Integer isRiskMonitorPlatform;

    @ApiModelProperty("是否大数据平台")
    @JsonProperty("is_big_data_platform")
    @Field("is_big_data_platform")
    private Integer isBigDataPlatform;
}
