package cn.ijiami.appcha.service;

import cn.ijiami.appcha.data.ai.AnalysisAppData;
import cn.ijiami.appcha.entity.statistics.EsAppLifeAiIndex;
import cn.ijiami.common.dto.CheckAiReportDto;
import cn.ijiami.common.dto.QueryAiReportAppDto;
import cn.ijiami.common.dto.QueryAiReportDto;
import cn.ijiami.common.vo.CheckAiReportVo;
import cn.ijiami.common.vo.QueryAiReportAppVo;
import cn.ijiami.common.vo.QueryAiReportVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.service.IEsBaseService;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Set;

/*** @ClassName EsAppLifeAiIndexService
 * @Description es中ai部署的指标数据
 * @Author dds
 * @Date 2025/8/12 17:35
 */
public interface EsAppLifeAiIndexService extends IEsBaseService<EsAppLifeAiIndex> {
    AnalysisAppData startAiReport(String enterpriseId, List<String> appIds);

    // 查询竞品企业
    Set<String> queryCompetitorEnterprise(String enterpriseId, List<String> appIds);

    List<EsAppLifeAiIndex> queryEsAppLifeAiIndex(String enterpriseId, List<String> names) throws ServiceException;

    QueryAiReportVo queryAiReport(QueryAiReportDto queryAiReportDto);

    QueryAiReportAppVo QueryAiReportApp(QueryAiReportAppDto queryAiReportAppDto) throws ServiceException;



}
