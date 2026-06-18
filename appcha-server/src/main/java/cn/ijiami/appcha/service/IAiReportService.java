package cn.ijiami.appcha.service;

import cn.ijiami.appcha.entity.AiReport;
import cn.ijiami.common.dto.*;
import cn.ijiami.common.vo.*;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * AI报告表 服务类
 * </p>
 *
 * @author dds
 * @since 2025-09-09
 */
public interface IAiReportService extends IService<AiReport> {
    Integer startAiReport(StartAiReportDto startAiReportDto) throws Exception;

    CheckAiReportVo checkEnterpriseAiReport(CheckAiReportDto checkAiReportDto);

    QueryAiReportVo queryAiReport(QueryAiReportDto queryAiReportAppDto);

    QueryReportDescVo queryLastReportDesc(QueryReportDescDto queryReportDescDto);

    DownloadReportVo downloadReport(DownloadReportDto downloadReportDto);

    CheckAiReportCreateVo checkAiReportCreate(CheckAiReportCreateDto checkAiReportCreateDto);

    UniAppPushDTO reportPushMessageTest(UniAppPushDTO uniAppPushDTO);

    UniAppPushDTO systemPushMessageTest(UniAppPushDTO uniAppPushDTO);
}
