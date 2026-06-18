package cn.ijiami.common.vo.knowcompany;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-1-29 17:46
 */

@Data
public class OverviewTimeCard {

    /** 时间：yyyy-MM-dd */
    @ApiModelProperty("时间")
    private String date;

    /** 关联的资产 */
    @ApiModelProperty("应用信息")
    private RepresentativeAppVo appInfo;

}
