package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/*** @ClassName IndustryDiversityModelVo
 * @Description TODO
 * @Author dds
 * @Date 2025/5/16 15:59
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "IndustryDiversityModelVo", description = "行业多样性的基础")
public class IndustryDiversityModelVo {
    @ApiModelProperty("行业数字资产数")
    private Integer industryAssetsCount;

    @ApiModelProperty("行业下的公司数")
    private Integer industryCompanyCount;

    @ApiModelProperty("行业ID")
    private String industryId;

    @ApiModelProperty("行业名称")
    private String industryName;

    // 企业资产数量
    @ApiModelProperty("企业下资产数量")
    private Integer companyAssetsCount;

    @ApiModelProperty("企业平均数字资产数")
    private BigDecimal companyAvgAssets;

    public Integer getIndustryAssetsCount() {
        return industryAssetsCount == null ? null : industryAssetsCount;
    }

    public Integer getIndustryCompanyCount() {
        return industryCompanyCount == null ? null : industryCompanyCount;
    }

    public Integer getCompanyAssetsCount() {
        return companyAssetsCount == null ? null : companyAssetsCount;
    }

}
