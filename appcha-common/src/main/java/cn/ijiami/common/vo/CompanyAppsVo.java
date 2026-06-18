package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 企业下的应用Vo
 */
@Data
@ApiModel(value = "CompanysAppVo", description = "company app")
public class CompanyAppsVo implements Serializable {

    @ApiModelProperty("应用id")
    private String id;

    @ApiModelProperty("应用名称")
    private String name;

    @ApiModelProperty("应用类型")
    private String appType;

    @ApiModelProperty("行业id")
    private String industryId;

    @ApiModelProperty("行业名称")
    private String industryName;

    @ApiModelProperty("下载量")
    private Long downloadCount;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;

}
