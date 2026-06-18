package cn.ijiami.common.vo.company.detail.common;

import cn.ijiami.common.enums.company.detail.RankLevelEnum;

import java.math.BigDecimal;

import cn.ijiami.common.enums.company.detail.AppTypeEnum;
import cn.ijiami.framework.common.pager.Pager;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 表格公共字段 Vo对象
 *
 * @author moxiaoning
 * @date 2025/2/25
 */
@Data
@ApiModel(value = "CompanyTableCommonVo", description = "表格公共字段 Vo对象")
public class CompanyTableCommonVo {

    @ApiModelProperty("应用Id")
    private String appId;

    @ApiModelProperty("资产名称")
    private String assetsName;

    @ApiModelProperty("资产类型")
    private AppTypeEnum appType;

    @ApiModelProperty("xxx指数的行业均值(不是排名)")
    private BigDecimal industryAvg;

    @ApiModelProperty("行业内企业名次")
    private Integer ranking;

    @ApiModelProperty("实际排名数据(后续雷达图计算会使用)")
    private Double rankValue;

    @ApiModelProperty("行业排名情况")
    private String industryRank;

    @ApiModelProperty("排名情况")
    private RankLevelEnum rankLevel;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;
}
