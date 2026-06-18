package cn.ijiami.common.vo.section;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author syf
 * @date 2025-12-11 11:22
 */
@Data
public class SectionRankingVo {

    /*@ApiModelProperty("数据截至日期")
    private String lastDate;

    @ApiModelProperty("板块排名数据")
    private List<SectionDataVo> sectionDataVoList;*/

    @ApiModelProperty("板块主键")
    private Long sectionId;

    @ApiModelProperty("排名")
    private Integer ranking;

    @ApiModelProperty("板块名称")
    private String sectionName;

    @ApiModelProperty("应用总数")
    private Long appNum;

    @ApiModelProperty("企业总数")
    private Long companyNum;

    @ApiModelProperty("应用下载总数")
    private Long appTotalDownloadNum;

    @ApiModelProperty("环比")
    private String relativeRatio;

}
