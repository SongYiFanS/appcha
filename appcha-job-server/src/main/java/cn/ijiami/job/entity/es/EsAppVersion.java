package cn.ijiami.job.entity.es;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "EsAppVersion", description = "es中版本号实体类")
public class EsAppVersion {

    /**
     * subVersionNo 子版本号
     */
    @ApiModelProperty(value = "子版本号")
    @JsonProperty("sub_version_no")
    @Field("sub_version_no")
    private String subVersionNo;

    /**
     * appVersionNo 主版本号
     */
    @ApiModelProperty(value = "主版本号")
    @JsonProperty("app_version_no")
    @Field("app_version_no")
    private String appVersionNo;

    /**
     * packageName 应用包名
     */
    @ApiModelProperty(value = "应用包名")
    @JsonProperty("package_name")
    @Field("package_name")
    private String packageName;

    /**
     * appId 应用ID
     */
    @ApiModelProperty(value = "应用ID")
    @JsonProperty("app_id")
    @Field("app_id")
    private String appId;

    /**
     * 应用图标
     */
    @ApiModelProperty(value = "应用图标")
    @JsonProperty("logo_path")
    @Field("logo_path")
    private String logoPath;

    /**
     * 应用名称
     */
    @ApiModelProperty(value = "应用名称")
    @JsonProperty("app_name")
    @Field("app_name")
    private String appName;

    /**
     * apk数量
     */
    @ApiModelProperty(value = "apk数量")
    @JsonProperty("package_count")
    @Field("package_count")
    private Integer packageCount;

    /**
     * 对象描述或备注，作为通用性说明字段
     */
    @ApiModelProperty(value = "描述")
    @JsonProperty("description")
    @Field("description")
    private String description;

    @TableField(exist = false)
    private String appType;

    public String getSubVersionNo() {
        return subVersionNo;
    }

    public void setSubVersionNo(String subVersionNo) {
        this.subVersionNo = subVersionNo;
    }

    public String getAppVersionNo() {
        return appVersionNo;
    }

    public void setAppVersionNo(String appVersionNo) {
        this.appVersionNo = appVersionNo;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getLogoPath() {
        return logoPath;
    }

    public void setLogoPath(String logoPath) {
        this.logoPath = logoPath;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public Integer getPackageCount() {
        return packageCount;
    }

    public void setPackageCount(Integer packageCount) {
        this.packageCount = packageCount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAppType() {
        return appType;
    }

    public void setAppType(String appType) {
        this.appType = appType;
    }
}
