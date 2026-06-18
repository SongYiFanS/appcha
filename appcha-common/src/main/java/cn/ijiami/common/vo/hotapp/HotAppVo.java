package cn.ijiami.common.vo.hotapp;

import cn.ijiami.common.enums.IndustryTypeEnum;
import cn.ijiami.common.search.CompanyEntityInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author syf
 * @date 2025-6-3 14:31
 */

@Data
@ApiModel(value = "HotAppVo", description = "热门新应用vo")
public class HotAppVo {

    @ApiModelProperty(value = "行业分类id")
    private Integer industryId;

    @ApiModelProperty(value = "行业分类名称")
    private String industryName;

    @ApiModelProperty(value = "应用id")
    private String appId;

    @ApiModelProperty(value = "应用名称")
    private String appName;

    @ApiModelProperty(value = "年")
    private Integer year;

    @ApiModelProperty(value = "月")
    private Integer month;

    @ApiModelProperty(value = "下载量")
    private Long downloadCount;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "上架时间")
    private String releaseDate;

    @ApiModelProperty(value = "评论")
    private Long commentInfo;

    @ApiModelProperty(value = "评分")
    private Double commentScore;

    @ApiModelProperty(value = "应用图标")
    private String appIcon;

    @ApiModelProperty("开发者")
    private List<CompanyEntityInfo> developCompanyList;

    @ApiModelProperty("运营者")
    private List<CompanyEntityInfo> businessCompanyList;

}
