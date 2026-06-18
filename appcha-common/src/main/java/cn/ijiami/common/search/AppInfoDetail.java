package cn.ijiami.common.search;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author dzy
 */
@Data
@ApiModel(value = "AppInfoDetail", description = "应用详情类")
public class AppInfoDetail {

    @ApiModelProperty("应用类型")
    private String appType;

    @ApiModelProperty("logo")
    private String logoPath;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("开发者")
    private List<CompanyEntityInfo> developCompanyList;

    @ApiModelProperty("运营者")
    private List<CompanyEntityInfo> businessCompanyList;

    @ApiModelProperty("所属分类")
    private Map<String,String> category;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("下载量")
    private Long allChannelDownTotal;

    @ApiModelProperty("应用简介")
    private String introduction;

    @ApiModelProperty("最早发布时间")
    private String startPublishTime;

    @ApiModelProperty("最早发布渠道")
    private String startPublishChannel;

    @ApiModelProperty("最新发布时间")
    private String lastPublishTime;

    @ApiModelProperty("最新发布渠道")
    private String lastPublishChannel;

    @ApiModelProperty("所属区域")
    private String area;

    @ApiModelProperty("应用商店数")
    private Integer channelCount;

    @ApiModelProperty("嵌入sdk数")
    private Integer sdkCount;

    @ApiModelProperty("关联应用ID")
    private String relationAppId;
}
