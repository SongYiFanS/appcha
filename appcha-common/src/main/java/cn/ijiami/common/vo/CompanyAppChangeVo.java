package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "CompanyAppChangeVo", description = "企业app变更")
public class CompanyAppChangeVo implements Serializable {

    private String id;

    @ApiModelProperty("变更时间")
    private String changeTime;

    @ApiModelProperty("应用名称")
    private String name;

    @ApiModelProperty("变更详情")
    private String changeDetail;

}
