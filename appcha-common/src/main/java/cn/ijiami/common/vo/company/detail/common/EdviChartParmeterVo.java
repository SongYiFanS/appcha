package cn.ijiami.common.vo.company.detail.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * edvi图形参数对象vo
 *
 * @author moxiaoning
 * @date 2025/2/26
 */
@Data
public class EdviChartParmeterVo {

    @ApiModelProperty("时间(用不到就忽略)")
    private Integer date;

    @ApiModelProperty("应用名称")
    private String assetsName;

    @ApiModelProperty("线性图参数")
    private Double value;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;

    public EdviChartParmeterVo() {
    }

    public EdviChartParmeterVo(Integer date, Double value) {
        this.date = date;
        this.value = value;
    }
}
