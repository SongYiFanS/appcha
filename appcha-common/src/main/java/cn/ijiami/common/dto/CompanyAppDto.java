package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "CompanyAppDto", description = "企业下应用dto")
public class CompanyAppDto implements Serializable {

    private int page;
    private int rows;

    @ApiModelProperty("企业id")
    private String id;

    @ApiModelProperty("资产类型 1-Android 2- iOS 3-公众号 4-小程序 5:算法 6:大模型 7:MCP 8:SDK")
    private String appType;

    @ApiModelProperty("导出类型 1 负面风险 2 通报风险 3 应用运营风险 4 行业布局 5 功能布局 6 企业应用变更 7 企业知识产权")
    private Integer exportType;

    @ApiModelProperty("行业id")
    private String industryId;

    @ApiModelProperty("年份")
    private String year;
}
