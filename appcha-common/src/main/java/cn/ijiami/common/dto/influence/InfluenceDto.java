package cn.ijiami.common.dto.influence;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName influenceDto
 * @Description 企业影响力指数查询入参类
 * @Author dds
 * @Date 2025/5/30 10:07
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "influenceDto", description = "企业指数查询")
public class InfluenceDto {
    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("企业id")
    private String companyId;
}
