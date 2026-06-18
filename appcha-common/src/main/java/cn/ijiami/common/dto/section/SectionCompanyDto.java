package cn.ijiami.common.dto.section;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author syf
 * @date 2025-12-29 14:39
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel(value = "SectionCompanyDto", description = "查询热门板块企业列表实体")
public class SectionCompanyDto {

    @ApiModelProperty("板块Id")
    private Long id;

    private int page;

    private int rows;

}
