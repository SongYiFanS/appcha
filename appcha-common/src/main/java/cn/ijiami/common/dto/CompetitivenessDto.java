package cn.ijiami.common.dto;

import cn.ijiami.common.enums.company.detail.AppTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author syf
 * @date 2025-5-26 15:35
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "CompetitivenessDto", description = "查询企业数字竞争力dto")
public class CompetitivenessDto {

    @ApiModelProperty("二级行业")
    private String industrySecondId;

    @ApiModelProperty("终端类型")
    private AppTypeEnum appTypeEnum;

    @ApiModelProperty("资产主键集合")
    private List<String> appIds;

    @ApiModelProperty("企业ID")
    private String companyId;

}
