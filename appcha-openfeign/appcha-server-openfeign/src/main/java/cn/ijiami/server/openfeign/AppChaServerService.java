package cn.ijiami.server.openfeign;

import cn.ijiami.common.dto.CompetitivenessDto;
import cn.ijiami.common.dto.TensionIndexDto;
import cn.ijiami.common.dto.UniAppPushDTO;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.dto.influence.InfluenceDto;
import cn.ijiami.common.vo.TensionIndexsVo;
import cn.ijiami.common.vo.company.detail.chart.CompanyCompetitivenessVo;
import cn.ijiami.common.vo.company.detail.edvi.CompanyEdviRadarSetVo;
import cn.ijiami.common.vo.influence.InfluenceInfoVo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/*** @ClassName AppChaServerService
 * @Description TODO
 * @Author dds
 * @Date 2025/6/16 14:20
 */
@RefreshScope
@FeignClient(value = "${ijiami-cloud-server-name:APPCHA-SERVER}")
public interface AppChaServerService {
    String CONTEXT_PATH = "/appcha";

    String REQUEST_MAPPING_DETAIL = "/common/companyDetail";
    // enterprise
    String REQUEST_MAPPING_ENTERPRISE = "/common/enterprise/risk";
    // competitiveness
    String REQUEST_MAPPING_COMPETITIVENESS = "/common/competitiveness";

    String REQUEST_MESSAGE_CENTER = "/message-center";

    @ApiOperation(value = "企业数字生命指数(总)", notes = "企业数字生命指数(总)")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING_DETAIL + "/getEdviAccountInfo")
    BaseResponse<CompanyEdviRadarSetVo> getEdviAccountInfo(@RequestBody CompanyDetailDto companyDetailDto);

    @ApiOperation(value = "企业数字扩张能力指数", notes = "企业数字扩张能力指数")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING_DETAIL + "/tension_index")
    BaseResponse<TensionIndexsVo> getTensionIndex(@RequestBody TensionIndexDto tensionIndexDto);

    @ApiOperation(value = "计算企业指标", notes = "根据企业ID计算企业的安全风险、合规风险、负面评价占比和数字可信度以及企业雷达图指标")
    @GetMapping(CONTEXT_PATH + REQUEST_MAPPING_ENTERPRISE + "/metrics")
    BaseResponse<Map<String, Object>> calculateMetrics(@ApiParam(value = "企业ID", required = true) @RequestParam(value = "id") String id);

    @ApiOperation(value = "企业数字竞争力图表", notes = "企业数字竞争力图表")
    @PostMapping(CONTEXT_PATH + REQUEST_MAPPING_COMPETITIVENESS + "/companyChart")
    BaseResponse<List<CompanyCompetitivenessVo>> companyChart(@RequestBody CompetitivenessDto competitivenessDto) throws IOException;

    @ApiOperation(value = "企业指数", notes = "企业指数")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING_DETAIL + "/enterprise_index")
    BaseResponse<InfluenceInfoVo> getEnterpriseIndex(@RequestBody InfluenceDto influenceDto);

    @ApiOperation(value = "消息推送", notes = "消息推送")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MESSAGE_CENTER + "/push/message")
    BaseResponse<InfluenceInfoVo> pushMessage(@RequestBody UniAppPushDTO uniAppPushDTO);
}
