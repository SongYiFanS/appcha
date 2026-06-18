package cn.ijiami.common.vo.company.detail.edvi;

import cn.ijiami.common.vo.company.detail.common.CompanyTableCommonVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author moxiaoning
 * @date 2025/2/24
 * @description$ 企业数字生命指数表格
 */
@Data
@ApiModel(value = "CompanyEdviTableVo", description = "企业数字生命指数表格")
public class CompanyEdviTableVo extends CompanyTableCommonVo {

    @ApiModelProperty("指数名称")
    private String indexName;

    @ApiModelProperty("企业指数")
    private String companyIndex;

    @ApiModelProperty("企业指数原值")
    private Double companyIndexValue;

    private String companyIndexType;

    public CompanyEdviTableVo(String indexName, String companyIndex, Double companyIndexValue,String companyIndexType) {
        this.indexName = indexName;
        this.companyIndex = companyIndex;
        this.companyIndexValue = companyIndexValue;
        this.companyIndexType = companyIndexType;
    }
}
