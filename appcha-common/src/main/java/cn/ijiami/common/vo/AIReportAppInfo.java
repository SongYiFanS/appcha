package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName AIReportAppInfo
 * @Description ai报告app信息
 * @Author dds
 * @Date 2025/9/10 10:05
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "AIReportAppInfo", description = "app针对报告相关信息")
public class AIReportAppInfo {

    @ApiModelProperty("appId")
    private String appId;

    @ApiModelProperty("app名称")
    private String appName;

    @ApiModelProperty("应用类型")
    private String appType;

    @ApiModelProperty("推送时间")
    private String publishTime;

    @ApiModelProperty("更新时间")
    private String updateTime;

    @ApiModelProperty("下载量")
    private String download;

    @ApiModelProperty("图标")
    private String logoPath;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;
}
