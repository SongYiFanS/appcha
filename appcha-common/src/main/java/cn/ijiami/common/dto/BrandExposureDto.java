package cn.ijiami.common.dto;

import cn.ijiami.common.enums.company.detail.AppTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName BrandExposureDto
 * @Description TODO
 * @Author dds
 * @Date 2025/6/4 14:14
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "BrandExposureDto", description = "查询应用的曝光度")
public class BrandExposureDto {

    @ApiModelProperty("公司id")
    private String companyId;

    @ApiModelProperty("行业")
    private String industryId;

    @ApiModelProperty("终端类型")
    private AppTypeEnum appTypeEnum;

    @ApiModelProperty("资产主键集合")
    private List<String> appNames;
}
