package cn.ijiami.common.vo.appdetails;

import cn.ijiami.common.vo.company.detail.CompanyInfoVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author syf
 * @date 2026-3-2 14:34
 */
@Data
@ApiModel(value = "EqualCompanyAppVo", description = "相同企业应用实体")
public class EqualCompanyAppVo {

    @ApiModelProperty("应用id")
    private String id;

    @ApiModelProperty("应用名称")
    private String name;

    @ApiModelProperty("应用类型")
    private String appType;

    @ApiModelProperty("应用图标")
    private String logoPath;

    @ApiModelProperty("发布时间")
    private String firstPublishTime;

    @ApiModelProperty("最新版本")
    private String latestVersion;

    @ApiModelProperty("更新日期")
    private String latestPublishTime;

    @ApiModelProperty("下载数量")
    private Long allChannelDownTotal;

    @ApiModelProperty("状态 0：停运，1：存活")
    private String status;

    @ApiModelProperty("开发者/运营者信息")
    private List<CompanyInfoVo> companyInfoVoList;

    @ApiModelProperty("渠道列表")
    private List<AppChannelVo> channelList;

}
