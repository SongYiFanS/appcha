package cn.ijiami.common.vo.company.detail;

import cn.ijiami.common.enums.company.detail.AppTypeEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liwei
 * @since 2025/02/26
 * @version 1.0
 * <p>
 *     数字资产信息
 * </p>
 */
@Data
@ApiModel(value = "DigitalAssetVo", description = "数字资产信息")
public class DigitalAssetVo {

    @ApiModelProperty("应用id")
    private String appId;

    @ApiModelProperty("数据资产")
    private String name;

    @ApiModelProperty("资产类型")
    private AppTypeEnum assetType;

    @ApiModelProperty("行业")
    private String industry;

    @ApiModelProperty("版本号")
    private String version;

    @ApiModelProperty("更新时间")
    private String updateTime;

    //@ApiModelProperty("境外传输")
    //private String outsideTransmission;

    //@ApiModelProperty("明文传输")
    //private String plaintextTransmission;

    @ApiModelProperty("数据安全合规风险")
    private String securityComplianceRisks;

    @ApiModelProperty("违规收集个人信息")
    private String illegalCollection;

    @ApiModelProperty("监管通报")
    private String regulatoryBulletin;

    @ApiModelProperty("恶意程序")
    private String evil;

    @ApiModelProperty("仿冒")
    private String counterfeit;

    @ApiModelProperty("盗版")
    private String piracy;

    @ApiModelProperty("签名被盗用")
    private String signUsurp;

    @ApiModelProperty("数据更新时间")
    private String modifyTime;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;
}