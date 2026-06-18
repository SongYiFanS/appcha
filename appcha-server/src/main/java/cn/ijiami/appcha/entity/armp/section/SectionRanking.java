package cn.ijiami.appcha.entity.armp.section;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2025-10-30 14:27
 */

@Data
@TableName(value = "zy_masp_section_ranking")
@ApiModel(value = "SectionRanking", description = "板块排名实体")
public class SectionRanking {

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "id", example = "id")
    private Long id;

    @TableField(value = "section_id")
    @ApiModelProperty(value = "板块主键", example = "板块主键")
    private Long sectionId;

    @TableField(value = "section_name")
    @ApiModelProperty(value = "板块名称", example = "板块名称")
    private String sectionName;

    @TableField(value = "ranking")
    @ApiModelProperty(value = "排名", example = "排名")
    private Integer ranking;

    @TableField(value = "sort_no")
    @ApiModelProperty(value = "排序号", example = "排序号")
    private Integer sortNo;

    @TableField(value = "year")
    @ApiModelProperty(value = "年", example = "年")
    private Integer year;

    @TableField(value = "month")
    @ApiModelProperty(value = "月", example = "月")
    private Integer month;

}
