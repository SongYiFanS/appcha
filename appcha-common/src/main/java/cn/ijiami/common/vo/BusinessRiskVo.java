package cn.ijiami.common.vo;

import cn.ijiami.common.search.FunctionEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "BusinessAppVo", description = "business risk app")
public class BusinessRiskVo {

    @ApiModelProperty("应用名称")
    private String name;

    @ApiModelProperty("应用类型")
    private String appType;

    @ApiModelProperty("功能类型")
    private List<FunctionEntity> functionList;

    @ApiModelProperty("最新版本")
    private String  latestVersion;

    @ApiModelProperty("功能类型全称")
    private String namePath;

    @ApiModelProperty("首次发布时间")
    private String firstPublishTime;

    @ApiModelProperty("最新发布时间")
    private String latestPublishTime;

    @ApiModelProperty("状态")
    private List<String> status;

    @ApiModelProperty("状态名称")
    private String statusName;
}
