package cn.ijiami.job.entity.statistics;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

import java.io.Serializable;

/**
 * @author dzy
 */
@Data
@ApiModel(value = "industry_number_assets", description = "行业数字资产表")
@TableName(value = "industry_number_assets")
public class IndustryNumberAssets implements Serializable {


    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "行业id")
    private String industryId;

    @ApiModelProperty(value = "行业名称")
    private String industryName;

    @ApiModelProperty(value = "应用类型")
    private String appType;

    @ApiModelProperty("行业下应用数量")
    private Integer industryAssetsCount;

    @ApiModelProperty("行业下企业数量")
    private Integer industryCompanyCount;

    @ApiModelProperty("行业热度排行")
    private Integer industryHotRanking;

    @ApiModelProperty("行业热度趋势  0 持平  1 下降 2 上升")
    private Integer hotTrend;

    @ApiModelProperty("行业数字资产排名")
    private Integer industryNumberAssetsRanking;

    @ApiModelProperty("行业资产排名趋势  0 持平  1 下降 2 上升")
    private Integer industryAssetsRankingTrend;

}
