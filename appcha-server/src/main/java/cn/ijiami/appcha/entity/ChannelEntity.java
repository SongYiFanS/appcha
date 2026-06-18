package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsFieldConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "ChannelEntity", description = "es中apk渠道列表实体类")
@Data
public class ChannelEntity {

    @ApiModelProperty("渠道创建时间")
    @JsonProperty(EsFieldConstant.FIELD_CHANNEL_CREATE_TIME)
    @Field(EsFieldConstant.FIELD_CHANNEL_CREATE_TIME)
    private String channelCreateTime;

    @ApiModelProperty("渠道id")
    @JsonProperty(EsFieldConstant.FIELD_CHANNEL_ID)
    @Field(EsFieldConstant.FIELD_CHANNEL_ID)
    private String channelId;

    @ApiModelProperty("渠道名称")
    @JsonProperty(EsFieldConstant.FIELD_CHANNEL_NAME)
    @Field(EsFieldConstant.FIELD_CHANNEL_NAME)
    private String channelName;

    @ApiModelProperty("渠道地址")
    @JsonProperty(EsFieldConstant.FIELD_DETAIL_URL)
    @Field(EsFieldConstant.FIELD_DETAIL_URL)
    private String detailUrl;

    @ApiModelProperty("渠道状态 3：正常 2：下载有效 1：网页有效 0：完全失效")
    @JsonProperty(EsFieldConstant.FIELD_DETAIL_URL_STATUS)
    @Field(EsFieldConstant.FIELD_DETAIL_URL_STATUS)
    private Integer detailUrlStatus;

    @ApiModelProperty("下载数量")
    @JsonProperty(EsFieldConstant.FIELD_DOWNLOAD_COUNT)
    @Field(EsFieldConstant.FIELD_DOWNLOAD_COUNT)
    private Long downloadCount;

    @ApiModelProperty("是否官方")
    @JsonProperty(EsFieldConstant.FIELD_IS_OFFICIAL_TAG)
    @Field(EsFieldConstant.FIELD_IS_OFFICIAL_TAG)
    private Integer isOfficialTag;

    @ApiModelProperty("下载地址")
    @JsonProperty(EsFieldConstant.FIELD_OUT_DOWN_URL)
    @Field(EsFieldConstant.FIELD_OUT_DOWN_URL)
    private String outDownUrl;

    @ApiModelProperty("内部地址")
    @JsonProperty(EsFieldConstant.FIELD_INSIDE_DOWN_URL)
    @Field(EsFieldConstant.FIELD_INSIDE_DOWN_URL)
    private String insideDownUrl;

    @ApiModelProperty("上架时间")
    @JsonProperty(EsFieldConstant.FIELD_PUBLISH_TIME)
    @Field(EsFieldConstant.FIELD_PUBLISH_TIME)
    private String publishTime;

    @ApiModelProperty("包名")
    @JsonProperty(EsFieldConstant.FIELD_PAGE_NAME)
    @Field(EsFieldConstant.FIELD_PAGE_NAME)
    private String channelPageName;

    @ApiModelProperty("渠道刷新时间")
    @JsonProperty(EsFieldConstant.FIELD_CHANNEL_REFRESH_TIME)
    @Field(EsFieldConstant.FIELD_CHANNEL_REFRESH_TIME)
    private String channelRefreshTime;

    @ApiModelProperty("名称相似度 小于50%，报警提示")
    @JsonProperty(EsFieldConstant.FIELD_NAME_SIMILAR)
    @Field(EsFieldConstant.FIELD_NAME_SIMILAR)
    private Integer nameSimilar;

    @ApiModelProperty("应用包版本号")
    @JsonProperty(EsFieldConstant.FIELD_VERSION)
    @Field(EsFieldConstant.FIELD_VERSION)
    private String version;

    @ApiModelProperty("名称异常截图路径")
    @JsonProperty("detail_screen_shot_path")
    @Field("detail_screen_shot_path")
    private String detailScreenShotPath;

    @ApiModelProperty("渠道是否失效(1 是 0 否)")
    @JsonProperty("flag_invalid")
    @Field("flag_invalid")
    private Integer flagInvalid;

    @ApiModelProperty("最近一次渠道url状态采集时间")
    @JsonProperty("url_status_spider_time")
    @Field("url_status_spider_time")
    private String urlStatusSpiderTime;
}
