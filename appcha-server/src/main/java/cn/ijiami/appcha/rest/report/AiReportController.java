package cn.ijiami.appcha.rest.report;

import cn.ijiami.appcha.entity.AiReport;
import cn.ijiami.appcha.entity.enums.ReportStatus;
import cn.ijiami.appcha.service.EsAppLifeAiIndexService;
import cn.ijiami.appcha.service.IAiReportService;
import cn.ijiami.appcha.service.IUniAppPushService;
import cn.ijiami.common.dto.*;
import cn.ijiami.common.enums.MessageTypeEnum;
import cn.ijiami.common.vo.*;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.zyn.framework.core.exception.ServiceException;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*** @ClassName AiReportController
 * @Description ai报告的控制类
 * @Author dds
 * @Date 2025/9/5 14:35
 */
@RestController
@RequestMapping("/report")
public class AiReportController {

    @Autowired
    private EsAppLifeAiIndexService esAppLifeAiIndexService;

    @Autowired
    private IAiReportService aiReportService;

    @ApiOperation(value = "发起ai报告", notes = "根据企业id + appIds进行组装ai报告需要的内容")
    @PostMapping("/start_ai_report")
    public BaseResponse<StartAiVo> startAiReport(@RequestBody StartAiReportDto startAiReportDto) throws Exception {
        Integer reportCreateStatus = aiReportService.startAiReport(startAiReportDto);
        return BaseResponse.SUCCESS(StartAiVo.builder().status(reportCreateStatus).build());
    }

    // 查询生成ai报告的列表
    @ApiOperation(value = "查询可以生成ai报告的列表", notes = "查询可以生成ai报告的列表")
    @PostMapping("/query_analysis_app")
    public BaseResponse<QueryAiReportAppVo> QueryAiReportApp(@RequestBody QueryAiReportAppDto queryAiReportAppDto) throws ServiceException {
        return BaseResponse.SUCCESS(esAppLifeAiIndexService.QueryAiReportApp(queryAiReportAppDto));
    }

    // 校验报告是否存在
    @ApiOperation(value = "校验报告是否存在", notes = "校验报告是否存在")
    @PostMapping("/check_enterprise_ai_report")
    public BaseResponse<CheckAiReportVo> checkEnterpriseAiReport(@RequestBody CheckAiReportDto checkAiReportDto) {
        CheckAiReportVo checkAiReportVo = aiReportService.checkEnterpriseAiReport(checkAiReportDto);
        return BaseResponse.SUCCESS(checkAiReportVo);
    }

    // 查询ai报告
    @ApiOperation(value = "查询ai报告", notes = "查询ai报告")
    @PostMapping("/query_ai_report")
    public BaseResponse<QueryAiReportVo> queryAiReport(@RequestBody QueryAiReportDto queryAiReportDto) {
        QueryAiReportVo queryAiReportVo = aiReportService.queryAiReport(queryAiReportDto);
        return BaseResponse.SUCCESS(queryAiReportVo);
    }

    // 查询ai报告的描述
    @ApiOperation(value = "查询ai报告的描述", notes = "查询ai报告的描述")
    @PostMapping("/query_last_report_desc")
    public BaseResponse<QueryReportDescVo> queryLastReportDesc(@RequestBody QueryReportDescDto queryAiReportDto) {
        QueryReportDescVo reportDesc = aiReportService.queryLastReportDesc(queryAiReportDto);
        return BaseResponse.SUCCESS(reportDesc);
    }

    @ApiOperation(value = "获取报告的下载地址", notes = "获取报告的下载地址")
    @PostMapping("/download_report")
    public BaseResponse<DownloadReportVo> downloadReport(@RequestBody DownloadReportDto downloadReportDto) {
        DownloadReportVo downloadReportVo = aiReportService.downloadReport(downloadReportDto);
        return BaseResponse.SUCCESS(downloadReportVo);
    }

    @ApiOperation(value = "获取报告的下载地址", notes = "获取报告的下载地址")
    @PostMapping("/check_enterprise_create_ai_report")
    public BaseResponse<CheckAiReportCreateVo> checkAiReportCreate(@RequestBody CheckAiReportCreateDto checkAiReportCreateDto) {
        CheckAiReportCreateVo checkAiReportCreate = aiReportService.checkAiReportCreate(checkAiReportCreateDto);
        return BaseResponse.SUCCESS(checkAiReportCreate);
    }


    @ApiOperation(value = "测试AI报告发送消息中心", notes = "测试AI报告发送消息中心")
    @PostMapping("/report_push_message_test")
    public BaseResponse<UniAppPushDTO> reportPushMessageTest(@RequestBody UniAppPushDTO uniAppPushDTO) {
        return BaseResponse.SUCCESS(aiReportService.reportPushMessageTest(uniAppPushDTO));
    }

    @ApiOperation(value = "系统消息发送消息中心", notes = "测试AI报告发送消息中心")
    @PostMapping("/system/report_push_message_test")
    public BaseResponse<UniAppPushDTO> systemPushMessageTest(@RequestBody UniAppPushDTO uniAppPushDTO) {
        return BaseResponse.SUCCESS(aiReportService.systemPushMessageTest(uniAppPushDTO));
    }


}
