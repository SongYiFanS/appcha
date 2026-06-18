package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "BulletinAppVo", description = "bulletin app")
public class BulletinAppVo implements Serializable {

    @ApiModelProperty("通报时间")
    private String bulletinTime;

    @ApiModelProperty("通报应用名称")
    private String appName;

    @ApiModelProperty("通报组织机构")
    private String organize;

    @ApiModelProperty("通报问题")
    private String problem;
}
