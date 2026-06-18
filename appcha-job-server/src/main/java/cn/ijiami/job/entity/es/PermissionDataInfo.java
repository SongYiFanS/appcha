package cn.ijiami.job.entity.es;

import cn.ijiami.job.constant.PermissionDataInfoContant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@Data
@ApiModel(value = "PermissionDataInfo", description = "es中隐私检测权限信息实体类")
public class PermissionDataInfo {

	@ApiModelProperty("权限别名")
    @JsonProperty(PermissionDataInfoContant.ALIAS_NAME)
    @Field(PermissionDataInfoContant.ALIAS_NAME)
    private String aliasName;
    
    @JsonProperty(PermissionDataInfoContant.APP_B1_COUNT)
    @Field(PermissionDataInfoContant.APP_B1_COUNT)
    private Integer appB1Count;
    
    @JsonProperty(PermissionDataInfoContant.APP_B2_COUNT)
    @Field(PermissionDataInfoContant.APP_B2_COUNT)
    private Integer appB2Count;
    
    @JsonProperty(PermissionDataInfoContant.APP_B3_COUNT)
    @Field(PermissionDataInfoContant.APP_B3_COUNT)
    private Integer appB3Count;
    
    @JsonProperty(PermissionDataInfoContant.APP_B4_COUNT)
    @Field(PermissionDataInfoContant.APP_B4_COUNT)
    private Integer appB4Count;
    
    @JsonProperty(PermissionDataInfoContant.APP_COUNT)
    @Field(PermissionDataInfoContant.APP_COUNT)
    private Integer appCount;
    
    @ApiModelProperty("主体类型 1APP 2SDK")
    @JsonProperty(PermissionDataInfoContant.EXECUTOR_TYPE)
    @Field(PermissionDataInfoContant.EXECUTOR_TYPE)
    private Integer executorType;
    
    @JsonProperty(PermissionDataInfoContant.GRADE)
    @Field(PermissionDataInfoContant.GRADE)
    private Integer grade;
    
    @JsonProperty(PermissionDataInfoContant.GROUP_NAME)
    @Field(PermissionDataInfoContant.GROUP_NAME)
    private String groupName;
    
    @JsonProperty(PermissionDataInfoContant.GROUP_REMARK)
    @Field(PermissionDataInfoContant.GROUP_REMARK)
    private String groupRemark;
    
    
    @JsonProperty(PermissionDataInfoContant.HARM)
    @Field(PermissionDataInfoContant.HARM)
    private String harm;
    
    @ApiModelProperty("是否是隐私检测权限(0-否 1-是)")
    @JsonProperty(PermissionDataInfoContant.IS_PRIVACY)
    @Field(PermissionDataInfoContant.IS_PRIVACY)
    private Integer isPrivacy;
    
    @ApiModelProperty("权限名称")
    @JsonProperty(PermissionDataInfoContant.NAME)
    @Field(PermissionDataInfoContant.NAME)
    private String name;
    
    @ApiModelProperty("权限分类(1传感器,2存储,3电话,4短信,5联系录,6麦克风,7日历,8通话记录,9位置,10相机,11其他)")
    @JsonProperty(PermissionDataInfoContant.PERMISSION_TYPE)
    @Field(PermissionDataInfoContant.PERMISSION_TYPE)
    private Integer permissionType;
    
    @ApiModelProperty("权限等级(Dangero US、Normal)")
    @JsonProperty(PermissionDataInfoContant.PROTECTION_LEVEL)
    @Field(PermissionDataInfoContant.PROTECTION_LEVEL)
    private String protectionLevel;
    
    @ApiModelProperty("备注")
    @JsonProperty(PermissionDataInfoContant.REMARK)
    @Field(PermissionDataInfoContant.REMARK)
    private String remark;
    
    @JsonProperty(PermissionDataInfoContant.SDK_B1_COUNT)
    @Field(PermissionDataInfoContant.SDK_B1_COUNT)
    private Integer sdkB1Count;
    
    @JsonProperty(PermissionDataInfoContant.SDK_B2_COUNT)
    @Field(PermissionDataInfoContant.SDK_B2_COUNT)
    private Integer sdkB2Count;
    
    @JsonProperty(PermissionDataInfoContant.SDK_B3_COUNT)
    @Field(PermissionDataInfoContant.SDK_B3_COUNT)
    private Integer sdkB3Count;
    
    @JsonProperty(PermissionDataInfoContant.SDK_B4_COUNT)
    @Field(PermissionDataInfoContant.SDK_B4_COUNT)
    private Integer sdkB4Count;
    
    @JsonProperty(PermissionDataInfoContant.SDK_COUNT)
    @Field(PermissionDataInfoContant.SDK_COUNT)
    private Integer sdkCount;
    
    @JsonProperty(PermissionDataInfoContant.STATEMENT_PERMISSION)
    @Field(PermissionDataInfoContant.STATEMENT_PERMISSION)
    private Integer statementPermission;
    
    @JsonProperty(PermissionDataInfoContant.TYPE)
    @Field(PermissionDataInfoContant.TYPE)
    private Integer type;
    
    @JsonProperty(PermissionDataInfoContant.USE_COUNT)
    @Field(PermissionDataInfoContant.USE_COUNT)
    private Integer useCount;
    
    @JsonProperty(PermissionDataInfoContant.USED)
    @Field(PermissionDataInfoContant.USED)
    private Integer used;

}
