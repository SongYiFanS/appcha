package cn.ijiami.appcha.entity.armp.category;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/*** @ClassName Category
 * @Description 应用分类
 * @Author dds
 * @Date 2025/9/5 14:18
 */
@Data
@ApiModel(value = "Category", description = "应用分类")
@TableName(value = "zy_bmp_category")
public class Category {

    @ApiModelProperty(value = "id")
    private String id;

    @ApiModelProperty(value = "分类名称")
    private String name;
}
