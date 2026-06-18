package cn.ijiami.job.entity.es;

import cn.ijiami.job.constant.EsPrivaryDetectionConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "PrivacySensitiveWord", description = "es中隐私检测敏感词实体类")
public class PrivacySensitiveWord {

    @ApiModelProperty("id")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ID)
    @Field(EsPrivaryDetectionConstant.FIELD_ID)
    private Integer id;

    @ApiModelProperty("敏感词类型id")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_TYPE_ID)
    @Field(EsPrivaryDetectionConstant.FIELD_TYPE_ID)
    private String typeId;
    
    @ApiModelProperty("敏感词类型名称")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_TYPE_NAME)
    @Field(EsPrivaryDetectionConstant.FIELD_TYPE_NAME)
    private String typeName;

    @ApiModelProperty("敏感词名称")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_NAME)
    @Field(EsPrivaryDetectionConstant.FIELD_NAME)
    private String name;

    @ApiModelProperty("敏感词")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_SENSITIVE_WORD)
    @Field(EsPrivaryDetectionConstant.FIELD_SENSITIVE_WORD)
    private String sensitiveWord;

    @ApiModelProperty("请求方式")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_METHOD)
    @Field(EsPrivaryDetectionConstant.FIELD_METHOD)
    private String method;

    @ApiModelProperty("域名")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_HOST)
    @Field(EsPrivaryDetectionConstant.FIELD_HOST)
    private String host;

    @ApiModelProperty("请求地址")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ADDRESS)
    @Field(EsPrivaryDetectionConstant.FIELD_ADDRESS)
    private String address;

    @ApiModelProperty("接口")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_URL)
    @Field(EsPrivaryDetectionConstant.FIELD_URL)
    private String url;

    @ApiModelProperty("代码片段")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_CODE)
    @Field(EsPrivaryDetectionConstant.FIELD_CODE)
    private String code;

    @ApiModelProperty("敏感等级")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_RISK_LEVEL)
    @Field(EsPrivaryDetectionConstant.FIELD_RISK_LEVEL)
    private String riskLevel;

    @ApiModelProperty("整改建议")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_SUGGESTION)
    @Field(EsPrivaryDetectionConstant.FIELD_SUGGESTION)
    private String suggestion;

    @ApiModelProperty("造图文件key")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_FILE_KEY)
    @Field(EsPrivaryDetectionConstant.FIELD_FILE_KEY)
    private String fileKey;

    @ApiModelProperty("主体")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_EXECUTOR)
    @Field(EsPrivaryDetectionConstant.FIELD_EXECUTOR)
    private String executor;

    @ApiModelProperty("主体类型 1APP 2SDK")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_EXECUTOR_TYPE)
    @Field(EsPrivaryDetectionConstant.FIELD_EXECUTOR_TYPE)
    private Integer executorType;

    @ApiModelProperty("函数调用栈")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_STACK_INFO)
    @Field(EsPrivaryDetectionConstant.FIELD_STACK_INFO)
    private String stackInfo;

    @ApiModelProperty("详细数据")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_DETAILS_DATA)
    @Field(EsPrivaryDetectionConstant.FIELD_DETAILS_DATA)
    private String detailsData;

    @ApiModelProperty("行为阶段 1授权前行为、2前台运行行为、3后台运行行为")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_BEHAVIOR_STAGE)
    @Field(EsPrivaryDetectionConstant.FIELD_BEHAVIOR_STAGE)
    private Integer behaviorStage;

    @ApiModelProperty("触发时间")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_STR_TIME)
    @Field(EsPrivaryDetectionConstant.FIELD_STR_TIME)
    private String strTime;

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

    @ApiModelProperty("触发时间")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ACTION_TIME)
    @Field(EsPrivaryDetectionConstant.FIELD_ACTION_TIME)
    private String actionTime;
    
    @ApiModelProperty("包名")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PACKAGE_NAME)
    @Field(EsPrivaryDetectionConstant.FIELD_PACKAGE_NAME)
    private String packageName;
    
    @ApiModelProperty("IP地址")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_IP)
    @Field(EsPrivaryDetectionConstant.FIELD_IP)
    private String ip;
    
    @ApiModelProperty("归属地")
    @JsonProperty(EsPrivaryDetectionConstant.ATTRIBUTIVELY)
    @Field(EsPrivaryDetectionConstant.ATTRIBUTIVELY)
    private String attributively;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTypeId() {
        return typeId;
    }

    public void setTypeId(String typeId) {
        this.typeId = typeId;
    }

    public String getTypeName() {
		return typeName;
	}

	public void setTypeName(String typeName) {
		this.typeName = typeName;
	}

	public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSensitiveWord() {
        return sensitiveWord;
    }

    public void setSensitiveWord(String sensitiveWord) {
        this.sensitiveWord = sensitiveWord;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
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

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }

    public String getFileKey() {
        return fileKey;
    }

    public void setFileKey(String fileKey) {
        this.fileKey = fileKey;
    }

    public String getExecutor() {
        return executor;
    }

    public void setExecutor(String executor) {
        this.executor = executor;
    }

    public Integer getExecutorType() {
        return executorType;
    }

    public void setExecutorType(Integer executorType) {
        this.executorType = executorType;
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

    public Integer getBehaviorStage() {
        return behaviorStage;
    }

    public void setBehaviorStage(Integer behaviorStage) {
        this.behaviorStage = behaviorStage;
    }

    public String getStrTime() {
        return strTime;
    }

    public void setStrTime(String strTime) {
        this.strTime = strTime;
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

    public String getActionTime() {
        return actionTime;
    }

    public void setActionTime(String actionTime) {
        this.actionTime = actionTime;
    }

	public String getPackageName() {
		return packageName;
	}

	public void setPackageName(String packageName) {
		this.packageName = packageName;
	}

	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	public String getAttributively() {
		return attributively;
	}

	public void setAttributively(String attributively) {
		this.attributively = attributively;
	}

	public PrivacySensitiveWord clone() {
		PrivacySensitiveWord tmp = new PrivacySensitiveWord();
        tmp.setId(this.getId());
        tmp.setTypeId(this.getTypeId());
        tmp.setTypeName(this.getTypeName());
        tmp.setName(this.getName());
        tmp.setSensitiveWord(this.getSensitiveWord());
        tmp.setMethod(this.getMethod());
        tmp.setHost(this.getHost());
        tmp.setAddress(this.getAddress());
        tmp.setUrl(this.getUrl());
        tmp.setCode(this.getCode());
        tmp.setRiskLevel(this.getRiskLevel());
        tmp.setSuggestion(this.getSuggestion());
        tmp.setFileKey(this.getFileKey());
        tmp.setExecutor(this.getExecutor());
        tmp.setExecutorType(this.getExecutorType());
        tmp.setStackInfo(this.getStackInfo());
        tmp.setDetailsData(this.getDetailsData());
        tmp.setBehaviorStage(this.getBehaviorStage());
        tmp.setStrTime(this.getStrTime());
        tmp.setPort(this.getPort());
        tmp.setCookie(this.getCookie());
        tmp.setProtocol(this.getProtocol());
        tmp.setActionTime(this.getActionTime());
        tmp.setPackageName(this.getPackageName());
        tmp.setIp(this.getIp());
        tmp.setAttributively(this.getAttributively());
        return tmp;
    }
}
