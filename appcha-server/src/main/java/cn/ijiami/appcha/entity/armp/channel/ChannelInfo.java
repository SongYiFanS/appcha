package cn.ijiami.appcha.entity.armp.channel;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:渠道信息实体类
 * @Author: psx
 * @Date: 2020/9/7
 */
@ApiModel(value = "ChannelInfo", description = "渠道信息实体类")
@Data
@TableName(value = "zy_masp_channel")
public class ChannelInfo {

    @ApiModelProperty(value = "主键")
    private String id;

    /**
     * description 备注
     */
    @ApiModelProperty(value = "备注")
    private String description;

    /**
     * failureCause 失效原因
     */
    @ApiModelProperty(value = "失效原因")
    private String failureCause;

    /**
     * failureTime 失效时间
     */
    @ApiModelProperty(value = "失效时间")
    private String failureTime;

    /**
     * areaName 区名称
     */
    @ApiModelProperty(value = "区名称")
    private String areaName;

    /**
     * areaId 区id
     */
    @ApiModelProperty(value = "区id")
    private String areaId;

    /**
     * city 市名称
     */
    @ApiModelProperty(value = "市名称")
    private String cityName;

    /**
     * city 市id
     */
    @ApiModelProperty(value = "市id")
    private String cityId;

    /**
     * provinceName 省份名
     */
    @ApiModelProperty(value = "省份名")
    private String provinceName;

    /**
     * provinceId 省份id
     */
    @ApiModelProperty(value = "省份id")
    private String provinceId;

    /**
     * countryName 国家名
     */
    @ApiModelProperty(value = "国家名")
    private String countryName;

    /**
     * countryId 国家id
     */
    @ApiModelProperty(value = "国家id")
    private String countryId;

    /**
     * clientCategory 客户端类别
     */
    @ApiModelProperty(value = "客户端类别")
    private String clientCategory;

    /**
     * platformCategory 平台类别
     */
    @ApiModelProperty(value = "平台类别")
    private String platformCategory;

    /**
     * weight 渠道权重
     */
    @ApiModelProperty(value = "渠道权重")
    private String weight;

    /**
     * status 渠道状态
     */
    @ApiModelProperty(value = "渠道状态")
    private String status;

    /**
     * address 渠道详细地址
     */
    @ApiModelProperty(value = "渠道详细地址")
    private String address;

    /**
     * channelUrl 渠道地址
     */
    @ApiModelProperty(value = "渠道地址")
    private String channelUrl;

    /**
     * channelType 渠道类别
     */
    @ApiModelProperty(value = "渠道类别")
    private String channelType;

    /**
     * companyName 企业名称
     */
    @ApiModelProperty(value = "企业ID")
    private String companyName;

    /**
     * companyId 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private String companyId;

    /**
     * channelName 渠道名称
     */
    @ApiModelProperty(value = " 渠道名称")
    private String name;

    /**
     * channelApkNum 应用数量
     */
    @TableField(exist = false)
    private long channelApkNum;

    /**
     * channelPackageNum 应用包数量
     */
    @TableField(exist = false)
    private long channelPackageNum;

    /**
     * 渠道检测任务是否可用 1 是,2否'
     */
    @ApiModelProperty(value = " 渠道检测任务是否可用 1 是,2否")
    private String isMonitorChannel;

    /**
     * 发现应用数
     */
    @ApiModelProperty(value ="发现应用数量")
    private Long findAppCount;

    /**
     * icp备案号
     */
    @ApiModelProperty(value = "icp备案号")
    private String icpRecordNumber;

    @ApiModelProperty("渠道是否失效(1 是 0 否)")
    private Integer flagInvalid;
}
