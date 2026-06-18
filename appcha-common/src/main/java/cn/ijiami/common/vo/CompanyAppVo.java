package cn.ijiami.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 企业下的应用Vo
 */
@Data
@ApiModel(value = "CompanyAppVo", description = "company app")
public class CompanyAppVo implements Serializable {

    @ApiModelProperty("应用id")
    private String id;

    @ApiModelProperty("应用名称")
    private String name;

    @ApiModelProperty("应用图标")
    private String logoPath;

    @ApiModelProperty("应用类型")
    private String appType;

    @ApiModelProperty(value = "行业热度排名")
    private Integer industryHotRanking;

    @ApiModelProperty(value = "行业热度趋势  2 上升 1 下降 0 持平")
    private Integer industryHotTrend;

    @ApiModelProperty(value = "行业数字资产数")
    private Integer industryAssetsCount;

    @ApiModelProperty(value = "行业热度趋势 2 上升 1 下降 0持平")
    private Integer industryAssetsTrend;

    @ApiModelProperty(value = "数字资产排名")
    private Long numberAssetRanking;

    @ApiModelProperty(value = "数字资产趋势 2 上升 1 下降 0持平")
    private Integer numberAssetTrend;

    @ApiModelProperty(value = "排名情况")
    private String rankingSituation;

    @ApiModelProperty("最新版本")
    private String latestVersion;

    @ApiModelProperty("最新发布时间")
    private String latestPublishTime;

    @ApiModelProperty("行业id")
    private String industryId;

    @ApiModelProperty("行业名称")
    private String industryName;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;
    @ApiModelProperty("描述信息")
    private String description;

//-----
    @ApiModelProperty("类别")
    private String category;
    @ApiModelProperty("应用产品")
    private String appProduct;
    @ApiModelProperty("备案编号")
    private String recordNumber;
    @ApiModelProperty("主要用途")
    private String mainPurpose;
    @ApiModelProperty("研发模式")
    private String developmentMode;
    @ApiModelProperty("属地")
    private String location;

    @ApiModelProperty("备案时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy/MM/dd")
    private Date recordTime;
    @ApiModelProperty("收藏量")
    private String collectCount;
    @ApiModelProperty("上线时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy/MM/dd")
    private Date onlineTime;

    @ApiModelProperty("调用数")
    private String callCount;

    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("是否收费")
    private Boolean isCharged;

    @ApiModelProperty("更新时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy/MM/dd")
    private Date updateTime;

    //资产类型
    private Integer digitalAssetType;

}
