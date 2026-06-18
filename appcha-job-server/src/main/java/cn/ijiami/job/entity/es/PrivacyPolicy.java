package cn.ijiami.job.entity.es;

import cn.ijiami.job.constant.EsPrivaryDetectionConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "PrivacyPolicy", description = "es中隐私检测合规实体类")
public class PrivacyPolicy {

    @ApiModelProperty("id")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ID)
    @Field(EsPrivaryDetectionConstant.FIELD_ID)
    private Integer id;

    @ApiModelProperty("合规风险检测项id")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_POLICY_ITEM_ID)
    @Field(EsPrivaryDetectionConstant.FIELD_POLICY_ITEM_ID)
    private Integer policyItemId;

    @ApiModelProperty("合规风险检测项item_no")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_POLICY_ITEM_NO)
    @Field(EsPrivaryDetectionConstant.FIELD_POLICY_ITEM_NO)
    private String policyItemNo;

    @ApiModelProperty("状态 1安全 2风险")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_STATUS)
    @Field(EsPrivaryDetectionConstant.FIELD_STATUS)
    private Integer status;

    @ApiModelProperty("详情信息")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_DETAIL_RESULT)
    @Field(EsPrivaryDetectionConstant.FIELD_DETAIL_RESULT)
    private String detailResult;

    @ApiModelProperty("创建时间")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_CREATE_TIME)
    @Field(EsPrivaryDetectionConstant.FIELD_CREATE_TIME)
    private String createTime;

    @ApiModelProperty("修改时间")
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_UPDATE_TIME)
    @Field(EsPrivaryDetectionConstant.FIELD_UPDATE_TIME)
    private String updateTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPolicyItemId() {
        return policyItemId;
    }

    public void setPolicyItemId(Integer policyItemId) {
        this.policyItemId = policyItemId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getDetailResult() {
        return detailResult;
    }

    public void setDetailResult(String detailResult) {
        this.detailResult = detailResult;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public String getPolicyItemNo() {
        return policyItemNo;
    }

    public void setPolicyItemNo(String policyItemNo) {
        this.policyItemNo = policyItemNo;
    }
}
