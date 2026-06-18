package cn.ijiami.common.vo;

import cn.ijiami.common.search.CompanyEntityInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AppSearchVo {

    @ApiModelProperty("id")
    private String id;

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

    @ApiModelProperty("更新日期")
    private String modifyTime;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("下载量")
    private Long allChannelDownTotal;

    @ApiModelProperty("应用简介")
    private String introduction;
}
