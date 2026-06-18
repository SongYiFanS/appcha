package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "CompanyKnowledgeVo", description = "企业知识产权")
public class CompanyKnowledgeVo implements Serializable {

    private String id;

    @ApiModelProperty("首次出版时间")
    private String firstPublishTime;

    @ApiModelProperty("应用名称")
    private String name;

    @ApiModelProperty("证书单位")
    private String certOrganize;

    @ApiModelProperty("详情信息")
    private String detail;
}
