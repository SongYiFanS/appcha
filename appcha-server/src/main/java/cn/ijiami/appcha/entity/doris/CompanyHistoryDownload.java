package cn.ijiami.appcha.entity.doris;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 *
 * 用于1分钟了解企业
 */
@Data
@ApiModel(value = "CompanyHistoryDownload", description = "企业历史下载量表")
@TableName("zy_masp_company_history_download")
public class CompanyHistoryDownload {

    @ApiModelProperty(value = "企业id")
    @TableField(value = "id")
    @JsonProperty("id")
    private String id;

    @ApiModelProperty(value = "年份")
    @TableField(value = "year")
    @JsonProperty("year")
    private Integer year;

    @ApiModelProperty(value = "月份")
    @TableField(value = "month")
    @JsonProperty("month")
    private Integer month;

    @ApiModelProperty(value = "下载量")
    @TableField(value = "total_download_count")
    @JsonProperty("total_download_count")
    private Long totalDownloadCount;

}
