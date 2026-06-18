package cn.ijiami.common.dto.company.detail;

import cn.ijiami.common.enums.company.detail.AppTypeEnum;
import cn.ijiami.common.search.OrderItem;
import cn.ijiami.framework.common.pager.Pager;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author moxiaoning
 * @date 2025/2/24
 * @description$ 企业详情dto
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "CompanyDetailDto", description = "企业详情dto")
public class CompanyDetailDto extends Pager {

    @ApiModelProperty("企业id")
    private String companyInfoId;
//    @ApiModelProperty("一级行业")
//    private String industryFirstId;
    @ApiModelProperty("终端类型")
    private AppTypeEnum appTypeEnum;
    @ApiModelProperty("app名称集合")
    private List<String> appNames;
    @ApiModelProperty("二级行业--未名确取值")
    private String industrySecondId;

    @ApiModelProperty("是否下架")
    private String isOffShelf;

    @ApiModelProperty("排序字段集合")
    private List<OrderItem> orderItemList;

}
