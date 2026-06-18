package cn.ijiami.common.vo.company.detail;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/*** @ClassName CompanyInfoVo
 * @Description 公司的列表信息
 * @Author dds
 * @Date 2025/7/22 9:30
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "CompanyInfoVo", description = "公司详情信息")
public class CompanyInfoVo {

    @ApiModelProperty("公司id")
    private String companyId;

    @ApiModelProperty("公司名称")
    private String companyName;
}
