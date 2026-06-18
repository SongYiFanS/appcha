package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsAppPackageInfoConstant;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.zyn.framework.es.domain.EsBusinessObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

@Accessors(chain = true)
@ToString
@ApiModel(value = "ESAppPackageInfo", description = "es中apk实体类")
@Document(indexName = "zy_masp_package_index")
@Data
public class EsPackageInfo extends EsBusinessObject {

    @ApiModelProperty("appId")
    @Field("app_id")
    @JsonProperty("app_id")
    private String appId;


    @ApiModelProperty("应用包md5")
    @Field("package_md5")
    @JsonProperty("package_md5")
    private String packageMd5;

    @ApiModelProperty("包名")
    @Field(EsAppPackageInfoConstant.FIELD_PACKAGE_NAME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_PACKAGE_NAME)
    private String packageName;

    @ApiModelProperty("应用包大小")
    @Field(EsAppPackageInfoConstant.FIELD_PACKAGE_SIZE)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_PACKAGE_SIZE)
    private String packageSize;

    @ApiModelProperty("版本号")
    @Field("app_version")
    @JsonProperty("app_version")
    private String appVersion;
    
    @ApiModelProperty("出版时间")
    @Field("publish_time")
    @JsonProperty("publish_time")
    private String publishTime;

    @ApiModelProperty("sdk列表")
    @Field("sdk_list")
    @JsonProperty("sdk_list")
    private List<SdkEntity> sdkList;

    @ApiModelProperty("渠道列表")
    @Field(EsAppPackageInfoConstant.FIELD_CHANNEL_LIST)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_CHANNEL_LIST)
    private List<ChannelEntity> channelList;
}
