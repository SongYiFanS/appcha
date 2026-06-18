package cn.ijiami.appcha.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value = "IndustryDownloadPublish", description = "行业下载量发版量")
@Data
@TableName(value = "industry_download_publish")
public class IndustryDownloadPublish {

    @TableId(value = "id")
    private String id;

    @ApiModelProperty(value = "行业名称")
    private String name;

    @ApiModelProperty(value = "年份")
    private String year;

    @ApiModelProperty(value = "下载量")
    private Long download;

    @ApiModelProperty(value = "发版量")
    private Integer publish;

}
