package cn.ijiami.common.vo;

import cn.ijiami.common.search.FunctionEntity;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 应用查企业应用首发
 */
@Data
@ApiModel(value = "EsAppPackageVo", description = "es package")
public class FirstAppPublishVo implements Serializable {

    private String id;

    @ApiModelProperty("应用类型")
    private String appType;

    @ApiModelProperty("功能分类列表")
    private List<FunctionEntity> functionList;

    @ApiModelProperty("应用名称")
    private String name;

    @ApiModelProperty("最早版本")
    private String firstVersion;

    @ApiModelProperty("首次出版时间")
    private String firstPublishTime;

}
