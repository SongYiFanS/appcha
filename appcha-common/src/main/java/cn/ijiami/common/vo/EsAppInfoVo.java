package cn.ijiami.common.vo;

import cn.ijiami.common.search.CompanyEntityInfo;
import cn.ijiami.common.search.FunctionEntity;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 应用查列表返回值
 */
@Data
@ApiModel(value = "ESAppInfoVo", description = "es app")
public class EsAppInfoVo implements Serializable {

    @ApiModelProperty("功能分类列表")
    private List<FunctionEntity> functionList;

    @ApiModelProperty("应用语言")
    private List<String> packageLanguage;

    @ApiModelProperty("最新版本")
    private String latestVersion;

    @ApiModelProperty("应用名称")
    private String name;

    @ApiModelProperty("android查询")
    private AndroidIosSearch androidSearch;

    @ApiModelProperty("ios查询")
    private AndroidIosSearch iosSearch;

    @ApiModelProperty("小程序查询")
    private MiniPubSearch miniSearch;

    @ApiModelProperty("公众号查询")
    private MiniPubSearch pubSearch;

    @ApiModelProperty("开发者")
    private List<CompanyEntityInfo> developCompanyList;

    @ApiModelProperty("运营者")
    private List<CompanyEntityInfo> businessCompanyList;

    @ApiModelProperty("应用简介")
    private String introduction;

    @ApiModelProperty("相关风险数")
    private Long riskCount;

    @ApiModelProperty("图标")
    private String logoPath;

    @ApiModelProperty("状态")
    private List<String> status;

    @ApiModelProperty("分数")
    private Long score;

    @ApiModelProperty("下载量")
    private Long allChannelDownTotal;

    /**
     * android、ios查询
     */
    public class AndroidIosSearch{

        private String id;

        @ApiModelProperty("版本数量")
        private Integer versionCount;

        @ApiModelProperty("应用类型(1-Android 2- iOS)")
        private String appType;

        @ApiModelProperty("最新版本")
        private String latestVersion;

        @ApiModelProperty("最新发布时间")
        private String latestPublishTime;

        @ApiModelProperty("排名")
        private Long order;

        public Integer getVersionCount() {
            return versionCount;
        }

        public void setVersionCount(Integer versionCount) {
            this.versionCount = versionCount;
        }

        public String getAppType() {
            return appType;
        }

        public void setAppType(String appType) {
            this.appType = appType;
        }

        public String getLatestVersion() {
            return latestVersion;
        }

        public void setLatestVersion(String latestVersion) {
            this.latestVersion = latestVersion;
        }

        public String getLatestPublishTime() {
            return latestPublishTime;
        }

        public void setLatestPublishTime(String latestPublishTime) {
            this.latestPublishTime = latestPublishTime;
        }

        public Long getOrder() {
            return order;
        }

        public void setOrder(Long order) {
            this.order = order;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }
    }


    public class MiniPubSearch{

        @ApiModelProperty("应用类型(3-公众号 4-小程序)")
        private String appType;

        @ApiModelProperty("二维码")
        private String qrcodePath;

        @ApiModelProperty("包名")
        private String packageName;

        @ApiModelProperty("粉丝数")
        private Long fansCount;

        @ApiModelProperty("图标")
        private String logoPath;

        public String getAppType() {
            return appType;
        }

        public void setAppType(String appType) {
            this.appType = appType;
        }

        public String getQrcodePath() {
            return qrcodePath;
        }

        public void setQrcodePath(String qrcodePath) {
            this.qrcodePath = qrcodePath;
        }

        public String getPackageName() {
            return packageName;
        }

        public void setPackageName(String packageName) {
            this.packageName = packageName;
        }

        public Long getFansCount() {
            return fansCount;
        }

        public void setFansCount(Long fansCount) {
            this.fansCount = fansCount;
        }

        public String getLogoPath() {
            return logoPath;
        }

        public void setLogoPath(String logoPath) {
            this.logoPath = logoPath;
        }
    }


}
