package cn.ijiami.common.vo;

import cn.ijiami.common.search.CompanyEntityInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@ApiModel(value = "CompanyGrowthVo", description = "企业成长性")
public class CompanyGrowthVo implements Serializable {

    @ApiModelProperty("企业id")
    private String companyId;

    @ApiModelProperty("企业下行业")
    private List<CompanyEntityInfo> companyIndustry;

    @ApiModelProperty("整个行业下的下载筏板两")
    private IndustryDownloadPublishVo industryDownloadPublishVo;

    @ApiModelProperty("行业ID")
    private String industryId;

    @ApiModelProperty("年份")
    private String year;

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

    @ApiModelProperty("月成长指数")
    private Map<Integer,Double> monthGrowthIndex;

    @ApiModelProperty("月排行")
    private Map<Integer,Integer> monthRanking;
}
