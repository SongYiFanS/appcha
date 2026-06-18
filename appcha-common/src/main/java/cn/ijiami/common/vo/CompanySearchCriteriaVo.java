package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 企业搜索条件筛选
 */
@Data
@ApiModel(value = "CompanySearchCriteriaVo", description = "企业搜索条件筛选")
public class CompanySearchCriteriaVo {

    @ApiModelProperty("id")
    private Integer id;

    @ApiModelProperty("筛选条件的值")
    private String value;
}
