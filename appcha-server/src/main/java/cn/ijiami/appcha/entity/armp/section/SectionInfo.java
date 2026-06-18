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
@TableName(value = "zy_masp_section_info")
@ApiModel(value = "SectionInfo", description = "板块信息实体")
public class SectionInfo {

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "id", example = "id")
    private Long id;

    @TableField(value = "section_name")
    @ApiModelProperty(value = "板块名称", example = "板块名称")
    private String sectionName;

    @TableField(value = "artificial_index")
    @ApiModelProperty(value = "人工调整指数", example = "人工调整指数")
    private Integer artificialIndex;

    @TableField("create_user_id")
    @ApiModelProperty(value = "创建人主键", example = "创建人主键")
    private String createUserId;

    @TableField("create_user_loginname")
    @ApiModelProperty(value = "创建人登录帐号", example = "创建人登录帐号")
    private String createUserLoginname;

    @TableField("create_time")
    @ApiModelProperty(value = "创建时间", example = "创建时间")
    private String createTime;

    @TableField("modify_user_id")
    @ApiModelProperty(value = "最后修改人主键", example = "最后修改人主键")
    private String modifyUserId;

    @TableField("modify_user_loginname")
    @ApiModelProperty(value = "最后修改人登录帐号", example = "最后修改人登录帐号")
    private String modifyUserLoginname;

    @TableField("modify_time")
    @ApiModelProperty(value = "修改时间", example = "修改时间")
    private String modifyTime;

}
