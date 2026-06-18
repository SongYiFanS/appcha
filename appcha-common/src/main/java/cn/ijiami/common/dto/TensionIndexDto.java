package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName TensionIndexDto
 * @Description 张力指数查询dto
 * @Author dds
 * @Date 2025/5/15 18:38
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "TensionIndexDto", description = "张力指数查询dto")
public class TensionIndexDto {
    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("企业id")
    private String companyId;
}
