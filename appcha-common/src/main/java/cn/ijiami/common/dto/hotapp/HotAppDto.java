package cn.ijiami.common.dto.hotapp;

import cn.ijiami.common.enums.IndustryTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-2-25 14:44
 */
@Data
@ApiModel(value = "HotAppDto", description = "热门新应用查询参数")
public class HotAppDto {

    @ApiModelProperty("行业分类")
    private IndustryTypeEnum industryTypeEnum;

    @ApiModelProperty("年月")
    private Integer yearMonth;

}
