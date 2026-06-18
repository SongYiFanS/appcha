package cn.ijiami.common.vo.company.detail;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class CompanyDataVo {

    private String label;
    private List<Double> data;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;
}
