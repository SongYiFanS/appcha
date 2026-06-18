package cn.ijiami.job.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

/*** @ClassName StartAiReportDto
 * @Description TODO
 * @Author dds
 * @Date 2025/8/29 14:44
 */
@Data
public class StartAiReportDto {

    @ApiModelProperty("应用id")
    private Set<String> appIds;

    @ApiModelProperty("企业id")
    private String  companyId;


}
