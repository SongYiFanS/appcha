package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName PlatformPenetrateRatioDto
 * @Description 查询平台渗透率的入参类
 * @Author dds
 * @Date 2025/5/12 14:44
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "PlatformPenetrateRatioDto", description = "透率的入参")
public class PlatformPenetrateRatioDto {
    // 公司id
    @ApiModelProperty("企业id")
    private String companyId;

    @ApiModelProperty("行业id")
    private String industryId;
}
