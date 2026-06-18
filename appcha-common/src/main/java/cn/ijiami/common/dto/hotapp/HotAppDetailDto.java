package cn.ijiami.common.dto.hotapp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-2-25 14:44
 */
@Data
@ApiModel(value = "HotAppDetailDto", description = "热门新应用查询参数")
public class HotAppDetailDto {

    @ApiModelProperty("行业分类")
    private Integer industryType;

    @ApiModelProperty("年月")
    private Integer yearMonth;

}
