package cn.ijiami.appcha.entity.armp.category;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "CategoryNew", description = "应用新的分类")
@TableName(value = "zy_masp_category")
public class CategoryNew {

    @ApiModelProperty("分类ID")
    private String id;
    @ApiModelProperty("分类名称")
    private String name;
    @ApiModelProperty("父分类ID")
    @TableField(value = "parent_id")
    private String parentId;
    @ApiModelProperty("分类层级（如1,2,3）")
    private String hierarchy;
    @ApiModelProperty("分类路径")
    @TableField(value = "name_path")
    private String namePath;
    @ApiModelProperty("一级分类名称")
    @TableField(value = "category_first_name")
    private String categoryFirstName;
    @ApiModelProperty("功能编码")
    @TableField(value = "function_code")
    private String functionCode;
    @ApiModelProperty("关键字")
    private String keyword;
    @ApiModelProperty("子功能类型")
    @TableField(exist = false)
    private List<CategoryNew> childCategoryNewList;
}
