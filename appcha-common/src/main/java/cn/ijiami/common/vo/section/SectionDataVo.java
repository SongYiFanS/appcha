package cn.ijiami.common.vo.section;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2025-12-11 11:22
 */
@Data
public class SectionDataVo {

    @ApiModelProperty("排名")
    private Integer ranking;

    @ApiModelProperty("板块名称")
    private String sectionName;

    @ApiModelProperty("应用总数")
    private Integer appNum;

    @ApiModelProperty("企业总数")
    private Integer companyNum;

    @ApiModelProperty("应用下载总数")
    private Integer appTotalDownloadNum;

}
