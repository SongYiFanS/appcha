package cn.ijiami.common.vo.company.detail.assetslife;

import java.math.BigDecimal;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author moxiaoning
 * @date 2025/2/25
 * @description$ 数字资产寿命Vo
 */
@Data
@ApiModel(value = "CompanyAssetsLifeVo", description = "数字资产寿命Vo")
public class CompanyAssetsLifeVo {

    @ApiModelProperty("公司名称")
    private String companyName;

    @ApiModelProperty("资产寿命")
    private Integer assetsLife;

    @ApiModelProperty("资产寿命行业均值")
    private BigDecimal industryAvgAssetsLife;

    @ApiModelProperty("行业名称")
    private String industryName;

    @ApiModelProperty("资产名称")
    private String assetsName;

    @ApiModelProperty("相对排名情况")
    private String rank;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;
}
