package cn.ijiami.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 数字资产返回VO
 *
 * @author hj
 * @since 2026-05-18
 */
@Data
@ApiModel(value = "DigitalAssetResultVo", description = "数字资产返回VO")
public class DigitalAssetResultVo {

    @ApiModelProperty("名称")
    private String name;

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
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date recordTime;

    @ApiModelProperty("收藏量")
    private String collectCount;

    @ApiModelProperty("上线时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date onlineTime;

    @ApiModelProperty("调用数")
    private String callCount;

    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("是否收费")
    private Boolean isCharged;

    @ApiModelProperty("最新版本")
    private String latestVersion;

    @ApiModelProperty("更新时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    @ApiModelProperty("描述")
    private String description;
    //资产类型
    private Integer digitalAssetType;
}
