package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "CompanyDownloadPublishVo", description = "企业下载和发版量")
public class IndustryDownloadPublishVo {

    @ApiModelProperty("年份")
    private String year;

    @ApiModelProperty("行业ID")
    private String industryId;

    @ApiModelProperty("下载量")
    private Double downloadCount;

    @ApiModelProperty("发版量")
    private Double publishCount;

    @ApiModelProperty("装机量")
    private Double installCount;

    @ApiModelProperty("招聘岗位")
    private Double jobCount;

    @ApiModelProperty("社保人数")
    private Double personCount;

}
