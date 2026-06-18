package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName MonthlyAppDataVo
 * @Description TODO
 * @Author dds
 * @Date 2025/6/4 11:52
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "MonthlyAppDataVo", description = "月度数据")
public class MonthlyAppDataVo {
    /**
     * appId
     */
    @ApiModelProperty("appId")
    private String appId;

    /**
     * app名称
     */
    @ApiModelProperty("app名称")
    private String appName;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;

    /**
     * app的基础月度指标
     */
    @ApiModelProperty("app月度指标")
    private List<AppEveMonthIndexInfoVo> appEveMonthIndexInfoVos;
}
