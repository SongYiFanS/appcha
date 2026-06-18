package cn.ijiami.appcha.entity.doris;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

@Data
@ApiModel(value = "AppDownloadMonthDetail", description = "应用下载量月份汇总表")
@TableName("zy_masp_app_download_month_detail")
public class AppDownloadMonthDetail {

    @ApiModelProperty(value = "应用id")
    @TableField(value = "id")
    @JsonProperty("id")
    private String id;

    @ApiModelProperty("行业id")
    @JsonProperty("industry_id")
    @TableField("industry_id")
    private String industryId;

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
