package cn.ijiami.job.dto;

import cn.ijiami.job.entity.es.EsAppPackageInfo;
import cn.ijiami.job.entity.statistics.SafeRisk;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zh
 */
@Data
public class SafeRiskDto {

	@ApiModelProperty("安全风险个数(高危安全漏洞数量)")
    private SafeRisk safeRisk;

    @ApiModelProperty("存在安全检测数据的最新版本apk-用于企业安全风险指数、可信度评分的计算")
    private EsAppPackageInfo latestVersionSafeDetectPackageInfo;
}
