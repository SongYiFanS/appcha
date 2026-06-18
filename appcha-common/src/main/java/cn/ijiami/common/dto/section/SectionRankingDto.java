package cn.ijiami.common.dto.section;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author syf
 * @date 2025-12-11 14:29
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel(value = "SectionRankingDto", description = "查询热门板块排名实体")
public class SectionRankingDto {

    @ApiModelProperty("年")
    private int year;

    @ApiModelProperty("月")
    private int month;

    private int page;

    private int rows;

}
