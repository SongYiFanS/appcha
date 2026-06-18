package cn.ijiami.job.entity.es;

import cn.ijiami.job.constant.EsPrivaryDetectionConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "PrivacyAction", description = "es中隐私检测行为实体类")
public class PrivacyAction {

    @ApiModelProperty("id")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ID)
    @Field(EsPrivaryDetectionConstant.FIELD_ID)
    private Integer id;

    @ApiModelProperty("行为id")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ACTION_ID)
    @Field(EsPrivaryDetectionConstant.FIELD_ACTION_ID)
    private String actionId;

    @ApiModelProperty("函数调用栈")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_STACK_INFO)
    @Field(EsPrivaryDetectionConstant.FIELD_STACK_INFO)
    private String stackInfo;

    @ApiModelProperty("详细数据")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_DETAILS_DATA)
    @Field(EsPrivaryDetectionConstant.FIELD_DETAILS_DATA)
    private String detailsData;

    @ApiModelProperty("行为触发时间")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ACTION_TIME)
    @Field(EsPrivaryDetectionConstant.FIELD_ACTION_TIME)
    private String actionTime;

    @ApiModelProperty("主体类型 1APP 2SDK")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_EXECUTOR_TYPE)
    @Field(EsPrivaryDetectionConstant.FIELD_EXECUTOR_TYPE)
    private Integer executorType;

    @ApiModelProperty("行为阶段 1授权前行为、2前台运行行为、3后台运行行为")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_BEHAVIOR_STAGE)
    @Field(EsPrivaryDetectionConstant.FIELD_BEHAVIOR_STAGE)
    private Integer behaviorStage;

    @ApiModelProperty("主体")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_EXECUTOR)
    @Field(EsPrivaryDetectionConstant.FIELD_EXECUTOR)
    private String executor;

    @ApiModelProperty("包名")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PACKAGE_NAME)
    @Field(EsPrivaryDetectionConstant.FIELD_PACKAGE_NAME)
    private String packageName;

    @ApiModelProperty("行为触发时间戳")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ACTION_TIME_STAMP)
    @Field(EsPrivaryDetectionConstant.FIELD_ACTION_TIME_STAMP)
    private Long actionTimeStamp;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getActionId() {
        return actionId;
    }

    public void setActionId(String actionId) {
        this.actionId = actionId;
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

    public String getActionTime() {
        return actionTime;
    }

    public void setActionTime(String actionTime) {
        this.actionTime = actionTime;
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

    public Long getActionTimeStamp() {
        return actionTimeStamp;
    }

    public void setActionTimeStamp(Long actionTimeStamp) {
        this.actionTimeStamp = actionTimeStamp;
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
    
    public PrivacyAction clone() {
    	PrivacyAction tmp = new PrivacyAction();
        tmp.setId(this.getId());
        tmp.setActionId(this.getActionId());
        tmp.setStackInfo(this.getStackInfo());
        tmp.setDetailsData(this.getDetailsData());
        tmp.setActionTime(this.getActionTime());
        tmp.setExecutorType(this.getExecutorType());
        tmp.setBehaviorStage(this.getBehaviorStage());
        tmp.setActionTimeStamp(this.getActionTimeStamp());
        tmp.setExecutor(this.getExecutor());
        tmp.setPackageName(this.getPackageName());
        return tmp;
    }
}
