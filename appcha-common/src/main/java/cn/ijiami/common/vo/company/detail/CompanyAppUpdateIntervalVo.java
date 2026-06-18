package cn.ijiami.common.vo.company.detail;

import cn.ijiami.common.vo.company.detail.common.CompanyTableCommonVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author moxiaoning
 * @date 2025/2/25
 * @description$ app更新间隔对象
 */
@Data
@ApiModel(value = "CompanyAppUpdateIntervalVo", description = "app更新间隔对象")
public class CompanyAppUpdateIntervalVo extends CompanyTableCommonVo {

    @ApiModelProperty("更新间隔天数")
    private Double intervalDays;

    @ApiModelProperty("行业id")
    private String industryId;
}
