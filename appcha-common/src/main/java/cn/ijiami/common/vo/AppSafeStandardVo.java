package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "AppSafeStandardVo", description = "应用安全规范")
public class AppSafeStandardVo implements Serializable {

    @ApiModelProperty("安全app数")
    private Long safeAppCount;

    @ApiModelProperty("低版本数")
    private Long channelLowVersionAppCount;

    @ApiModelProperty("企业app数")
    private Long companyAppCount;

    @ApiModelProperty("代码规范数")
    private Long highRiskAppCount;

    @ApiModelProperty("安装文件数")
    private Long installFileCount;

    @ApiModelProperty("未加固应用数")
    private Long noReinforceAppCount;

    @ApiModelProperty("个人信息合规数")
    private Long privacyRiskAppCount;
}
