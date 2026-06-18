package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsPrivaryDetectionConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "PrivacyIpAddress", description = "es中隐私检测网络通讯实体类")
public class PrivacyIpAddress {

    @ApiModelProperty("id")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ID)
    @Field(EsPrivaryDetectionConstant.FIELD_ID)
    private Integer id;

    @ApiModelProperty("IP地址")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_IP)
    @Field(EsPrivaryDetectionConstant.FIELD_IP)
    private String ip;

    @ApiModelProperty("域名")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_HOST)
    @Field(EsPrivaryDetectionConstant.FIELD_HOST)
    private String host;

    @ApiModelProperty("归属地")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ADDRESS)
    @Field(EsPrivaryDetectionConstant.FIELD_ADDRESS)
    private String address;

    @ApiModelProperty("访问次数")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_COUNTER)
    @Field(EsPrivaryDetectionConstant.FIELD_COUNTER)
    private Integer counter;

    @ApiModelProperty("是否为境外IP")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_OUTSIDE)
    @Field(EsPrivaryDetectionConstant.FIELD_OUTSIDE)
    private Integer outside;

    @ApiModelProperty("主体类型 1APP 2SDK")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_EXECUTOR_TYPE)
    @Field(EsPrivaryDetectionConstant.FIELD_EXECUTOR_TYPE)
    private Integer executorType;

    @ApiModelProperty("主体")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_EXECUTOR)
    @Field(EsPrivaryDetectionConstant.FIELD_EXECUTOR)
    private String executor;

    @ApiModelProperty("调用栈")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_STACK_INFO)
    @Field(EsPrivaryDetectionConstant.FIELD_STACK_INFO)
    private String stackInfo;

    @ApiModelProperty("详细数据")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_DETAILS_DATA)
    @Field(EsPrivaryDetectionConstant.FIELD_DETAILS_DATA)
    private String detailsData;

    @ApiModelProperty("触发时间")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_STR_TIME)
    @Field(EsPrivaryDetectionConstant.FIELD_STR_TIME)
    private String strTime;

    @ApiModelProperty("行为阶段 1授权前行为、2前台运行行为、3后台运行行为")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_BEHAVIOR_STAGE)
    @Field(EsPrivaryDetectionConstant.FIELD_BEHAVIOR_STAGE)
    private Integer behaviorStage;

    @ApiModelProperty("行为时间")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ACTION_TIME)
    @Field(EsPrivaryDetectionConstant.FIELD_ACTION_TIME)
    private String actionTime;

    @ApiModelProperty("端口")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PORT)
    @Field(EsPrivaryDetectionConstant.FIELD_PORT)
    private String port;

    @ApiModelProperty("cookie")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_COOKIE)
    @Field(EsPrivaryDetectionConstant.FIELD_COOKIE)
    private String cookie;

    @ApiModelProperty("协议")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PROTOCOL)
    @Field(EsPrivaryDetectionConstant.FIELD_PROTOCOL)
    private String protocol;
    
    @ApiModelProperty("url")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_URL)
    @Field(EsPrivaryDetectionConstant.FIELD_URL)
    private String url;
    
    @ApiModelProperty("包名")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PACKAGE_NAME)
    @Field(EsPrivaryDetectionConstant.FIELD_PACKAGE_NAME)
    private String packageName;
    
    @ApiModelProperty("request数据")
    @JsonProperty("request_data")
    @Field("request_data")
    private String requestData;
    
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getCounter() {
        return counter;
    }

    public void setCounter(Integer counter) {
        this.counter = counter;
    }

    public Integer getOutside() {
        return outside;
    }

    public void setOutside(Integer outside) {
        this.outside = outside;
    }

    public Integer getExecutorType() {
        return executorType;
    }

    public void setExecutorType(Integer executorType) {
        this.executorType = executorType;
    }

    public String getExecutor() {
        return executor;
    }

    public void setExecutor(String executor) {
        this.executor = executor;
    }

    public String getStackInfo() {
        return stackInfo;
    }

    public void setStackInfo(String stackInfo) {
        this.stackInfo = stackInfo;
    }

    public String getDetailsData() {
        return detailsData;
    }

    public void setDetailsData(String detailsData) {
        this.detailsData = detailsData;
    }

    public String getStrTime() {
        return strTime;
    }

    public void setStrTime(String strTime) {
        this.strTime = strTime;
    }

    public Integer getBehaviorStage() {
        return behaviorStage;
    }

    public void setBehaviorStage(Integer behaviorStage) {
        this.behaviorStage = behaviorStage;
    }

    public String getActionTime() {
        return actionTime;
    }

    public void setActionTime(String actionTime) {
        this.actionTime = actionTime;
    }

    public String getPort() {
        return port;
    }

    public void setPort(String port) {
        this.port = port;
    }

    public String getCookie() {
        return cookie;
    }

    public void setCookie(String cookie) {
        this.cookie = cookie;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getPackageName() {
		return packageName;
	}

	public void setPackageName(String packageName) {
		this.packageName = packageName;
	}

	public String getRequestData() {
		return requestData;
	}

	public void setRequestData(String requestData) {
		this.requestData = requestData;
	}
    
	@Override
	public String toString() {
		return "PrivacyIpAddress [id=" + id + ", ip=" + ip + ", host=" + host + ", address=" + address + ", counter="
				+ counter + ", outside=" + outside + ", executorType=" + executorType + ", executor=" + executor
				+ ", stackInfo=" + stackInfo + ", detailsData=" + detailsData + ", strTime=" + strTime
				+ ", behaviorStage=" + behaviorStage + ", actionTime=" + actionTime + ", port=" + port + ", cookie="
				+ cookie + ", protocol=" + protocol + ", url=" + url + ", packageName=" + packageName + ", requestData="
				+ requestData + "]";
	}

	public PrivacyIpAddress clone() {
		PrivacyIpAddress tmp = new PrivacyIpAddress();
        tmp.setId(this.getId());
        tmp.setIp(this.getIp());
        tmp.setHost(this.getHost());
        tmp.setAddress(this.getAddress());
        tmp.setCounter(this.getCounter());
        tmp.setOutside(this.getOutside());
        tmp.setExecutorType(this.getExecutorType());
        tmp.setExecutor(this.getExecutor());
        tmp.setStackInfo(this.getStackInfo());
        tmp.setDetailsData(this.getDetailsData());
        tmp.setStrTime(this.getStrTime());
        tmp.setBehaviorStage(this.getBehaviorStage());
        tmp.setActionTime(this.getActionTime());
        tmp.setPort(this.getPort());
        tmp.setCookie(this.getCookie());
        tmp.setProtocol(this.getProtocol());
        tmp.setUrl(this.getUrl());
        tmp.setPackageName(this.getPackageName());
        tmp.setRequestData(this.getRequestData());
        return tmp;
    }
}
