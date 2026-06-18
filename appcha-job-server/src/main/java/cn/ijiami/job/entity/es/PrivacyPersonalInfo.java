package cn.ijiami.job.entity.es;

import cn.ijiami.job.constant.EsPrivaryDetectionConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "PrivacyPersonalInfo", description = "es中隐私检测个人信息实体类")
public class PrivacyPersonalInfo {

    @ApiModelProperty("id")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ID)
    @Field(EsPrivaryDetectionConstant.FIELD_ID)
    private Integer id;

    @ApiModelProperty("类型id")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_TYPE_ID)
    @Field(EsPrivaryDetectionConstant.FIELD_TYPE_ID)
    private String typeId;
    
    @ApiModelProperty("类型名称")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_TYPE_NAME)
    @Field(EsPrivaryDetectionConstant.FIELD_TYPE_NAME)
    private String typeName;

    @ApiModelProperty("个人信息")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_NAME)
    @Field(EsPrivaryDetectionConstant.FIELD_NAME)
    private String name;

    @ApiModelProperty("关键词")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_SENSITIVE_WORD)
    @Field(EsPrivaryDetectionConstant.FIELD_SENSITIVE_WORD)
    private String sensitiveWord;

    @ApiModelProperty("敏感词id")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_SENSITIVE_ID)
    @Field(EsPrivaryDetectionConstant.FIELD_SENSITIVE_ID)
    private String sensitiveId;

    @ApiModelProperty("路径")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PATH)
    @Field(EsPrivaryDetectionConstant.FIELD_PATH)
    private String path;

    @ApiModelProperty("内容")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_CONTENT)
    @Field(EsPrivaryDetectionConstant.FIELD_CONTENT)
    private String content;

    @ApiModelProperty("图片文件key")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_FILE_KEY)
    @Field(EsPrivaryDetectionConstant.FIELD_FILE_KEY)
    private String fileKey;

    @ApiModelProperty("主体类型 1APP 2SDK")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_EXECUTOR_TYPE)
    @Field(EsPrivaryDetectionConstant.FIELD_EXECUTOR_TYPE)
    private Integer executorType;

    @ApiModelProperty("行为阶段 1授权前行为、2前台运行行为、3后台运行行为")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_BEHAVIOR_STAGE)
    @Field(EsPrivaryDetectionConstant.FIELD_BEHAVIOR_STAGE)
    private Integer behaviorStage;

    @ApiModelProperty("函数调用栈")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_STACK_INFO)
    @Field(EsPrivaryDetectionConstant.FIELD_STACK_INFO)
    private String stackInfo;

    @ApiModelProperty("触发时间")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ACTION_TIME)
    @Field(EsPrivaryDetectionConstant.FIELD_ACTION_TIME)
    private String actionTime;

    @ApiModelProperty("主体")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_EXECUTOR)
    @Field(EsPrivaryDetectionConstant.FIELD_EXECUTOR)
    private String executor;
    
    @ApiModelProperty("包名")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PACKAGE_NAME)
    @Field(EsPrivaryDetectionConstant.FIELD_PACKAGE_NAME)
    private String packageName;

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

    public String getSensitiveId() {
        return sensitiveId;
    }

    public void setSensitiveId(String sensitiveId) {
        this.sensitiveId = sensitiveId;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getFileKey() {
        return fileKey;
    }

    public void setFileKey(String fileKey) {
        this.fileKey = fileKey;
    }

    public Integer getExecutorType() {
        return executorType;
    }

    public void setExecutorType(Integer executorType) {
        this.executorType = executorType;
    }

    public Integer getBehaviorStage() {
        return behaviorStage;
    }

    public void setBehaviorStage(Integer behaviorStage) {
        this.behaviorStage = behaviorStage;
    }

    public String getStackInfo() {
        return stackInfo;
    }

    public void setStackInfo(String stackInfo) {
        this.stackInfo = stackInfo;
    }

    public String getActionTime() {
        return actionTime;
    }

    public void setActionTime(String actionTime) {
        this.actionTime = actionTime;
    }

    public String getExecutor() {
        return executor;
    }

    public void setExecutor(String executor) {
        this.executor = executor;
    }

	public String getPackageName() {
		return packageName;
	}

	public void setPackageName(String packageName) {
		this.packageName = packageName;
	}

	public PrivacyPersonalInfo clone() {
		PrivacyPersonalInfo tmp = new PrivacyPersonalInfo();
        tmp.setId(this.getId());
        tmp.setTypeId(this.getTypeId());
        tmp.setTypeName(this.getTypeName());
        tmp.setName(this.getName());
        tmp.setSensitiveWord(this.getSensitiveWord());
        tmp.setSensitiveId(this.getSensitiveId());
        tmp.setPath(this.getPath());
        tmp.setContent(this.getContent());
        tmp.setFileKey(this.getFileKey());
        tmp.setExecutorType(this.getExecutorType());
        tmp.setBehaviorStage(this.getBehaviorStage());
        tmp.setStackInfo(this.getStackInfo());
        tmp.setActionTime(this.getActionTime());
        tmp.setExecutor(this.getExecutor());
        tmp.setPackageName(this.getPackageName());
        return tmp;
    }
}
