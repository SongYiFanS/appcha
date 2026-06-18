package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsFieldConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "AppChannelEntity", description = "es中app的渠道列表实体类")
public class AppChannelEntity {

    @ApiModelProperty("渠道id")
    @JsonProperty(EsFieldConstant.FIELD_CHANNEL_ID)
    @Field(EsFieldConstant.FIELD_CHANNEL_ID)
    private String channelId;

    @ApiModelProperty("渠道名称")
    @JsonProperty(EsFieldConstant.FIELD_CHANNEL_NAME)
    @Field(EsFieldConstant.FIELD_CHANNEL_NAME)
    private String channelName;

    @ApiModelProperty("下载数")
    @JsonProperty("down_count")
    @Field("down_count")
    private Long downCount;

    @ApiModelProperty("渠道url状态")
    @JsonProperty("channel_url_status")
    @Field("channel_url_status")
    private String channelUrlStatus;

    @ApiModelProperty("渠道创建时间")
    @JsonProperty(EsFieldConstant.FIELD_CHANNEL_CREATE_TIME)
    @Field(EsFieldConstant.FIELD_CHANNEL_CREATE_TIME)
    private String channelCreateTime;

    @ApiModelProperty("渠道版本最后更新时间")
    @JsonProperty(EsFieldConstant.FIELD_CHANNEL_VERSION_PUBLISH_TIME)
    @Field(EsFieldConstant.FIELD_CHANNEL_VERSION_PUBLISH_TIME)
    private String latestVersionPublishTime;
    
    @ApiModelProperty("渠道应用最新版本")
    @JsonProperty("latest_version")
    @Field("latest_version")
    private String latestVersion;

    public String getChannelId() {
        return channelId;
    }

    public void setChannelId(String channelId) {
        this.channelId = channelId;
    }

    public String getChannelName() {
        return channelName;
    }

    public void setChannelName(String channelName) {
        this.channelName = channelName;
    }

    public Long getDownCount() {
        return downCount;
    }

    public void setDownCount(Long downCount) {
        this.downCount = downCount;
    }

    public String getChannelUrlStatus() {
        return channelUrlStatus;
    }

    public void setChannelUrlStatus(String channelUrlStatus) {
        this.channelUrlStatus = channelUrlStatus;
    }

    public String getChannelCreateTime() {
        return channelCreateTime;
    }

    public void setChannelCreateTime(String channelCreateTime) {
        this.channelCreateTime = channelCreateTime;
    }

	public String getLatestVersion() {
		return latestVersion;
	}

	public void setLatestVersion(String latestVersion) {
		this.latestVersion = latestVersion;
	}

    public String getLatestVersionPublishTime() {
        return latestVersionPublishTime;
    }

    public void setLatestVersionPublishTime(String latestVersionPublishTime) {
        this.latestVersionPublishTime = latestVersionPublishTime;
    }
}
