package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel(value = "AppSearchDto", description = "app查询参数")
public class AppSearchDto implements Serializable {

    private int page;
    private int rows;

    @ApiModelProperty("综合名称")
    private String name;

    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("应用名称")
    private String appName;

    @ApiModelProperty("应用包名")
    private String packageName;

    @ApiModelProperty("应用MD5")
    private String packageMd5;

    @ApiModelProperty("注册资本")
    private List<Integer> registrationCapital;

    @ApiModelProperty("起始资本")
    private Long startRegistrationCapital;

    @ApiModelProperty("起始资本")
    private Long endRegistrationCapital;


    @ApiModelProperty("登记状态")
    private List<String> existStatus;

    @ApiModelProperty("功能类型名称")
    private List<String> categoryName;

    @ApiModelProperty("应用类型")
    private String appType;

    @ApiModelProperty("是否查询正常页面")
    private String isNormal;
}
