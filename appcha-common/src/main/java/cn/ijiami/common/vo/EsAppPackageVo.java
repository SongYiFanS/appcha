package cn.ijiami.common.vo;

import cn.ijiami.common.search.FunctionEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 应用查应用包返回值
 */
@Data
@ApiModel(value = "EsAppPackageVo", description = "es package")
public class EsAppPackageVo implements Serializable {

   private String id;

    @ApiModelProperty("功能分类列表")
    private List<FunctionEntity> functionList;

   @ApiModelProperty("应用名称")
   private String name;

   @ApiModelProperty("版本号")
   private String appVersion;

    @ApiModelProperty("发布时间")
   private String publishTime;

}
