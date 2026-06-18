package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.data.ai.AnalysisAppData;
import cn.ijiami.appcha.entity.AiReport;
import cn.ijiami.appcha.entity.enums.ReportStatus;
import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.appcha.mapper.AiReportMapper;
import cn.ijiami.appcha.service.EsAppLifeAiIndexService;
import cn.ijiami.appcha.service.IAiReportService;
import cn.ijiami.appcha.service.ICompanyLifeIndexService;
import cn.ijiami.appcha.service.IUniAppPushService;
import cn.ijiami.appcha.util.ExceptionMessage;
import cn.ijiami.appcha.util.MarkdownContentExtractorUtil;
import cn.ijiami.appcha.util.MarkdownToPdfToLocal;
import cn.ijiami.auth.user.UserContext;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.*;
import cn.ijiami.common.enums.MessageSourceEnum;
import cn.ijiami.common.enums.MessageTypeEnum;
import cn.ijiami.common.vo.*;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.openfeign.IJohCompanyOfflineApiFeign;
import cn.ijiami.user.openfeign.IUserVipService;
import cn.ijiami.user.openfeign.MessageApiFeign;
import cn.ijiami.user.openfeign.UserAccountApiFeign;
import cn.zyn.framework.core.exception.ServiceException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * <p>
 * AI报告表 服务实现类
 * </p>
 *
 * @author dds
 * @since 2025-09-09
 */
@Slf4j
@Service
public class AiReportServiceImpl extends ServiceImpl<AiReportMapper, AiReport> implements IAiReportService {

    @Autowired
    private EsAppLifeAiIndexService esAppLifeAiIndexService;

    @Autowired
    private ICompanyLifeIndexService companyLifeIndexService;

    @Autowired
    private IJohCompanyOfflineApiFeign ijohCompanyOfflineApiFeign;

    @Autowired
    private MessageApiFeign messageApiFeign;

    @Autowired
    private MarkdownToPdfToLocal markdownToPdfToLocal;
    @Resource
    IUserVipService iUserVipService;

    @Autowired
    private IUniAppPushService iUniAppPushService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private final static String CREATE_AI_REPORT_LOCK = "appcha:create_ai_report";

    private final static String CREATE_AI_REPORT_CALCULATE_LOCK = "appcha:create_ai_report_calculate";
    // reverse
    private final static String CREATE_AI_REPORT_REVERSE_LOCK = "appcha:create_ai_report_reverse";

    private final static String CREATE_AI_REPORT_FINISH_LOCK = "appcha:ai_report_finish";

    @Value("${fg.notify.report.finish.templateId:339838}")
    private String reportFinishTemplateId;

    @Override
    public Integer startAiReport(StartAiReportDto startAiReportDto) throws Exception {
        // 校验企业的任务是否都跑完。
        UserContext userContext = UserContextHolder.getUserContext();

        List<AiReport> reports = super.lambdaQuery().eq(AiReport::getUserId, userContext.getUserId())
                //.in(AiReport::getStatus, Lists.newArrayList(ReportStatus.DRAFT, ReportStatus.INITIALIZATION, ReportStatus.EXECUTING,ReportStatus.DATA_PREPARATION))
                .ge(AiReport::getCreateTime, Date.from(LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).atZone(TimeZone.getDefault().toZoneId()).toInstant()))
               .list();
        if (reports.size() >= 5) {
            return 1;
        }
        EsCompanyLifeIndex esCompanyLifeIndex = companyLifeIndexService.querySingeCompanyLifeIndexById(startAiReportDto.getEnterpriseId());
        // 增加前置校验
        if (Objects.isNull(esCompanyLifeIndex) || StringUtils.isEmpty(esCompanyLifeIndex.getFinishCalculate()) || !StringUtils.equals("1", esCompanyLifeIndex.getFinishCalculate())) {
            log.info("企业{}数据未完成计算无法进行报告计算，请稍后查询", esCompanyLifeIndex.getName());
            Preconditions.checkArgument(false, "企业数据未完成计算无法进行报告计算，请稍后查询");
        }

        List<String> appIds;
        if (null != startAiReportDto.getAppIds()){
            appIds = startAiReportDto.getAppIds();
        }else {
            //兼容移动端历史版本，根据应用名称集合查询数据
            appIds = findByAppIds(startAiReportDto.getAppNames(),startAiReportDto.getEnterpriseId());
        }

        AiReport aiReport = AiReport.builder()
                .userId(userContext.getUserId())
                .enterpriseId(startAiReportDto.getEnterpriseId())
                .enterpriseName(esCompanyLifeIndex.getName())
                .appIds(appIds)
                .reportName(esCompanyLifeIndex.getName())
                .reportDesc("")
                .status(ReportStatus.DRAFT)
                .build();
        /*if (Objects.isNull(esCompanyLifeIndex) || StringUtils.isEmpty(esCompanyLifeIndex.getFinishCalculate()) || !StringUtils.equals("1", esCompanyLifeIndex.getFinishCalculate())) {
            // 说明没有离线任务没有计算完成
            //创建一个ai报告的任务挂着,等待离线任务计算完成，拉起来进行计算
            log.info("创建一个ai报告任务挂在,等待离线任务计算完成，拉起来进行计算 {}", startAiReportDto.getEnterpriseId());

            // 后面恢复成DRAFT
            aiReport.setStatus(ReportStatus.DRAFT);
        } else {
            log.info("准备发起生成ai报告的企业id为 {}", startAiReportDto.getEnterpriseId());
            aiReport.setStatus(ReportStatus.DRAFT);
        }*/
        super.save(aiReport);

        AiReport aiReportNew = super.lambdaQuery()
                .eq(AiReport::getEnterpriseId, startAiReportDto.getEnterpriseId())
                .eq(AiReport::getStatus, ReportStatus.COMPLETED.getValue())
                .orderByDesc(AiReport::getCreateTime)
                .last("limit 1")
                .one();
        if (null != aiReportNew) {
            boolean legalRiskResult = hasValidData(aiReportNew.getLegalRiskResult());
            boolean teamResult = hasValidData(aiReportNew.getTeamResult());
            if (legalRiskResult && teamResult){
                aiReport.setLegalRiskResult(aiReportNew.getLegalRiskResult());
                aiReport.setTeamResult(aiReportNew.getTeamResult());
                // 更新团队信息
                super.updateById(aiReport);
                return 2;
            }
        }
        // 调用fegin接口，发起，团队信息采集
        JSONObject captureEnterpriseTeamInfo = new JSONObject();
        captureEnterpriseTeamInfo.put("companyId", startAiReportDto.getEnterpriseId());
        log.info("获取ai的基础参数为的企业id为 {}", startAiReportDto.getEnterpriseId());
        try {
            ijohCompanyOfflineApiFeign.createAiTask(captureEnterpriseTeamInfo);
        } catch (Exception e) {
            log.error("发起抓取企业报告的id {} 失败 {}", startAiReportDto.getEnterpriseId(), ExceptionMessage.getStackTrace(e));
            Preconditions.checkArgument(false, "未知错误");
        }
        return 2;
    }

    private boolean hasValidData(String value) {
        return StringUtils.isNotBlank(value)
                && !"暂无数据".equals(value);
    }

    private List<String> findByAppIds(List<String> appNames, String enterpriseId) throws ServiceException {
        Map<String,String> map = new HashMap<>();
        for (String appName : appNames) {
            QueryAiReportAppDto queryAiReportAppDto = new QueryAiReportAppDto();
            queryAiReportAppDto.setAppName(appName);
            queryAiReportAppDto.setCompanyId(enterpriseId);
            queryAiReportAppDto.setPage(1);
            queryAiReportAppDto.setSize(10);
            QueryAiReportAppVo queryAiReportAppVo = esAppLifeAiIndexService.QueryAiReportApp(queryAiReportAppDto);
            if (queryAiReportAppVo != null){
                List<AIReportAppInfo> aiReportAppInfos = queryAiReportAppVo.getApps();
                map.put(aiReportAppInfos.get(0).getAppId(),aiReportAppInfos.get(0).getAppType());
            }
        }
        //如果只存在相同的应用类型
        if (new HashSet<>(map.values()).size() <= 1){
            return new ArrayList<>(map.keySet());
        }
        map.entrySet().removeIf(entry -> "2".equals(entry.getValue()));
        return new ArrayList<>(map.keySet());
    }

    /**
     * 发起自己与竞品插队
     *
     * @throws Exception
     */
    @Scheduled(cron = "0/59 * * * * ?")
    public void retryCalculate() {

        log.info("开始做自己以及竞品插队");
        // 基于 redisTemplate 使用setnx 锁
        Boolean lockResult = redisTemplate.opsForValue().setIfAbsent(CREATE_AI_REPORT_CALCULATE_LOCK, "1", 4, TimeUnit.SECONDS);
        if (lockResult == null || !lockResult) {
            log.info("查询报告任务正在执行中");
            return;
        }
        List<AiReport> reports = super.lambdaQuery()
                .eq(AiReport::getStatus, ReportStatus.DRAFT)
                .list();
        if (CollectionUtils.isEmpty(reports)) {
            return;
        }
        for (AiReport report : reports) {
            try {
                //获取竞品企业
                Set<String> competitorEnterpriseIds = esAppLifeAiIndexService.queryCompetitorEnterprise(report.getEnterpriseId(), report.getAppIds());
                competitorEnterpriseIds.add(report.getEnterpriseId());
                Set<String> competitorEnterpriseIdsNew = new HashSet<>();
                for(String enterpriseId : competitorEnterpriseIds){
                    String lockKey = CREATE_AI_REPORT_CALCULATE_LOCK + enterpriseId;
                    Boolean lockEnterpriseResult = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 30, TimeUnit.DAYS);
                    if (lockEnterpriseResult == null || !lockEnterpriseResult) {
                        log.info("企业id{}正在插队中", report.getEnterpriseId());
                        continue;
                    }
                    competitorEnterpriseIdsNew.add(enterpriseId);
                }
                if(CollectionUtils.isEmpty(competitorEnterpriseIdsNew)){
                    // 直接设置为初始化
                    report.setStatus(ReportStatus.INITIALIZATION);
                    super.updateById(report);
                    continue;
                }
                // 构建插队的企业信息
                JSONObject dto = new JSONObject();
                dto.put("enterpriseIds", competitorEnterpriseIdsNew);
                dto.put("aiReportId", report.getId());
                log.info("发起插队数据 {}", dto.toJSONString());
                ijohCompanyOfflineApiFeign.createExposureTask(dto);
                // 设置状态为数据准备中
                report.setStatus(ReportStatus.DATA_PREPARATION);
                super.updateById(report);
            } catch (Exception e) {
                log.info("发送数据失败");
            }
        }
    }

    @Scheduled(cron = "0/59 * * * * ?")
    public void reverseStatusInitialization() {
        // CREATE_AI_REPORT_REVERSE_LOCK
        Boolean lockResult = redisTemplate.opsForValue().setIfAbsent(CREATE_AI_REPORT_REVERSE_LOCK, "1", 4, TimeUnit.SECONDS);
        if (lockResult == null || !lockResult) {
            log.info("转换状态在执行中");
            return;
        }
        List<AiReport> reports = super.lambdaQuery()
                .eq(AiReport::getStatus, ReportStatus.DATA_PREPARATION)
                .list();
        if(CollectionUtils.isEmpty(reports)){
            return;
        }
        for (AiReport report : reports) {
            // 校验report的创建时间是localdatetime跟当前相比是否超过30分钟
            if(report.getCreateTime().plusMinutes(30).isBefore(LocalDateTime.now())){
                log.info("转换状态的报告企业id{}", report.getEnterpriseId());
                super.lambdaUpdate().set(AiReport::getStatus, ReportStatus.INITIALIZATION)
                        .eq(AiReport::getId, report.getId())
                        .eq(AiReport::getStatus, ReportStatus.DATA_PREPARATION)
                        .update();
            }
        }
    }

    /**
     * 55 S执行一次
     *
     * @throws Exception
     */
    @Scheduled(cron = "0/50 * * * * ?")
    public void queryReportRun() {
        log.info("开始执行查询报告任务");
        // 基于 redisTemplate 使用setnx 锁
        Boolean lockResult = redisTemplate.opsForValue().setIfAbsent(CREATE_AI_REPORT_LOCK, "1", 4, TimeUnit.SECONDS);
        if (lockResult == null || !lockResult) {
            log.info("查询报告任务正在执行中");
            return;
        }
        List<AiReport> reports = super.lambdaQuery()
                .eq(AiReport::getStatus, ReportStatus.INITIALIZATION)
                .list();
        if (CollectionUtils.isEmpty(reports)) {
            return;
        }
        try {
            for (AiReport report : reports) {
                //TODO 做测试，后续移除判断注释
                EsCompanyLifeIndex esCompanyLifeIndex = companyLifeIndexService.querySingeCompanyLifeIndexById(report.getEnterpriseId());
                if (Objects.isNull(esCompanyLifeIndex) || StringUtils.isEmpty(esCompanyLifeIndex.getFinishCalculate()) || !StringUtils.equals("1", esCompanyLifeIndex.getFinishCalculate())) {
                    log.info("企业{}数据未完成计算无法进行报告计算，请稍后查询", report.getReportName());
                    continue;
                }
                if (Objects.nonNull(report) && StringUtils.isNotEmpty(report.getLegalRiskResult())) {
                    // 创建 ai报告的记录
                    try {
                        log.info("创建 ai报告的基础数据为 {}", JSON.toJSONString(report));
                        AnalysisAppData analysisAppData = esAppLifeAiIndexService.startAiReport(report.getEnterpriseId(), report.getAppIds());
                        // 创建 ai报告的记录
                        analysisAppData.setLegalRiskResult(report.getLegalRiskResult());
                        analysisAppData.setTeamResult(report.getTeamResult());
                        // 把analysisAppData 转成JSONObject
                        String json = JSON.toJSONString(
                                analysisAppData,
                                SerializerFeature.WriteMapNullValue,
                                SerializerFeature.WriteNullStringAsEmpty,
                                SerializerFeature.WriteNullListAsEmpty,
                                SerializerFeature.WriteNullNumberAsZero,
                                SerializerFeature.WriteNullBooleanAsFalse
                        );
                        JSONObject jsonObject = JSONObject.parseObject(json);
                        jsonObject.put("reportId", report.getId());
                        log.info("生成ai报告的参数为 {}", jsonObject.toJSONString());

                        ijohCompanyOfflineApiFeign.createAiContentTask(jsonObject);
                        report.setStatus(ReportStatus.EXECUTING);
                        super.updateById(report);
                    } catch (Exception e) {
                        log.error("创建ai报告任务失败 报告企业id {} 失败 {}", report.getEnterpriseId(), ExceptionMessage.getStackTrace(e));
                    }
                }
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Scheduled(cron = "0/50 * * * * ?")
    public void aiReportFinishHandler() {
        log.info("处理ai报告生成完成的数据执行开始");
        Boolean lockResult = redisTemplate.opsForValue().setIfAbsent(CREATE_AI_REPORT_FINISH_LOCK, "1", 4, TimeUnit.SECONDS);
        if (lockResult == null || !lockResult) {
            log.info("处理完成的报告正在执行中");
            return;
        }
        List<AiReport> reports = super.lambdaQuery()
                .eq(AiReport::getStatus, ReportStatus.REPORT_FINISH)
                .list();
        if (CollectionUtils.isEmpty(reports)) {
            return;
        }
        for (AiReport report : reports) {
            try {
                // report中的create转换成时间戳
                Long createTime =  report.getCreateTime()
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli();
                String path = markdownToPdfToLocal.convertMarkdownToPdf(report.getReportContent(), report.getReportName(),createTime);
                //打印下 path
                log.info("路径为 {}", path);
                // 获取文件流
                // 获取上传后的地址
                super.lambdaUpdate()
                        .set(AiReport::getStatus, ReportStatus.COMPLETED)
                        .set(AiReport::getUrl, path)
                        .eq(AiReport::getId, report.getId()).update();

                //发送
                UniAppPushDTO uniAppPushDTO = new UniAppPushDTO();
                uniAppPushDTO.setUserId(report.getUserId());
                uniAppPushDTO.setMessageType(MessageTypeEnum.REPORT);
                uniAppPushDTO.setMessageTitle("AI报告分析完成");
                uniAppPushDTO.setMessageNote(report.getEnterpriseName()+"AI报告分析完成");
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("id", report.getEnterpriseId());
                jsonObject.put("reportCreateTime",report.getCreateTime());
                uniAppPushDTO.setMessageVariable(jsonObject.toJSONString());
                iUniAppPushService.pushMessage(uniAppPushDTO);

                // 进行基于 userId 发短信
                SendShortMessageByUserIdDto sendShortMessageByUserIdDto = SendShortMessageByUserIdDto.builder()
                        .userId(report.getUserId())
                        .templateId(Integer.parseInt(reportFinishTemplateId))
                        .msg(report.getEnterpriseName())
                        .build();
                // 发送短信
                BaseResponse<Boolean> sendShortMessageResult = messageApiFeign.sendShortMessageByUserId(sendShortMessageByUserIdDto);
                log.info("发送短信状态 {},结果 {}", sendShortMessageResult.getStatus(), sendShortMessageResult.getData());
                if (sendShortMessageResult.getStatus() == 200) {
                    if (sendShortMessageResult.getData()) {
                        log.info("发送短信成功ai报告id {}", report.getId());
                        continue;
                    }
                    log.info("发送短信失败ai报告id {}", report.getId());
                } else {
                    log.info("发送短信失败ai报告id {}", report.getId());
                }
            } catch (Exception e) {
                log.error("报告处理异常-报告id {},异常信息 {}", report.getId(), ExceptionMessage.getStackTrace(e));
            }
        }

    }

    @Override
    public CheckAiReportVo checkEnterpriseAiReport(CheckAiReportDto checkAiReportDto) {
        AiReport report = super.lambdaQuery()
                .eq(AiReport::getEnterpriseId, checkAiReportDto.getEnterpriseId())
                .eq(AiReport::getStatus, ReportStatus.COMPLETED)
                .last("order by id desc limit 1").one();
        return CheckAiReportVo.builder()
                .reportExist(Objects.nonNull(report))
                .reportCreateTime(Objects.nonNull(report) ? report.getCreateTime() : null)
                .build();
    }

    @Override
    public QueryAiReportVo queryAiReport(QueryAiReportDto queryAiReportAppDto) {
        // 使用分页查询AI报告
        Page<AiReport> page = new Page<>(queryAiReportAppDto.getPage(), queryAiReportAppDto.getSize());

        // 构建查询条件
        LambdaQueryWrapper<AiReport> queryWrapper = new LambdaQueryWrapper<>();
        UserContext userContext = UserContextHolder.getUserContext();
        if (Objects.isNull(userContext)) {
            userContext = new UserContext();
            userContext.setUserId(10003187L);
        }

        // 根据企业ID查询
        queryWrapper.eq(AiReport::getUserId, userContext.getUserId());

        // 按创建时间倒序排列
        queryWrapper.orderByDesc(AiReport::getCreateTime);

        // 执行分页查询
        Page<AiReport> resultPage = this.page(page, queryWrapper);

        List<AiReport> aiReportList = resultPage.getRecords();
        List<ReportInfo> reports = aiReportList.stream().map(aiReport -> ReportInfo.builder()
                .id(aiReport.getId())
                .enterpriseId(aiReport.getEnterpriseId())
                .reportDesc(aiReport.getReportDesc())
                .reportUrl(aiReport.getUrl())
                .reportContent(aiReport.getReportContent())
                .reportCreateTime(aiReport.getCreateTime())
                .status(aiReport.getStatus().getValue())
                .reportName(aiReport.getReportName() + ".pdf")
                .build()).collect(Collectors.toList());

        // 转换为VO对象
        QueryAiReportVo queryAiReportVo = new QueryAiReportVo();
        queryAiReportVo.setTotal(resultPage.getTotal());
        queryAiReportVo.setReports(reports);
        return queryAiReportVo;
    }

    @Override
    public QueryReportDescVo queryLastReportDesc(QueryReportDescDto queryReportDescDto) {
        AiReport report = super.lambdaQuery()
                .eq(AiReport::getEnterpriseId, queryReportDescDto.getEnterpriseId())
                .eq(AiReport::getStatus, ReportStatus.COMPLETED)
                .last("order by id desc limit 1").one();
        if (Objects.isNull(report)) {
            return QueryReportDescVo.builder().reportDesc("").build();
        }
        return QueryReportDescVo.builder().reportDesc(report.getReportDesc()).createTime(report.getCreateTime()).build();
    }

    /**
     * 或者下载报告的地址
     *
     * @param downloadReportDto
     * @return
     */
    @Override
    public DownloadReportVo downloadReport(DownloadReportDto downloadReportDto) {
        Long userId = UserContextHolder.getUserId();
        AiReport report = null;
        if (StringUtils.isNotEmpty(downloadReportDto.getEnterpriseId())) {
            report = super.lambdaQuery()
                    .eq(AiReport::getEnterpriseId, downloadReportDto.getEnterpriseId())
                    //.eq(AiReport::getUserId, userContext.getUserId())
                    .eq(AiReport::getStatus, ReportStatus.COMPLETED)
                    .last("order by id desc limit 1").one();
        } else {
            report = super.lambdaQuery()
                    .eq(AiReport::getId, downloadReportDto.getId())
                    //.eq(AiReport::getUserId, userContext.getUserId())
                    .eq(AiReport::getStatus, ReportStatus.COMPLETED)
                    .last("order by id desc limit 1").one();
        }
        Boolean userVip=false;
        if (Objects.nonNull(userId)){
            //使用api 调用防止jwt中数据过期 不能及时生效
            BaseResponse<Boolean> booleanBaseResponse= iUserVipService.checkUserVip(userId);
            userVip=booleanBaseResponse.getData();
        }

        if (Objects.isNull(userId)||!userVip){
            //游客/非vip用户 限定返回内容
            String replace_title="2.1.1";
            String reportContent=report.getReportContent();
            if (!reportContent.contains(replace_title)){
                if (reportContent.contains("2.1")){
                    replace_title="2.1";
                }else {
                    replace_title="二、市场与竞争分析";
                }
            }
            //将url设置成null 文本替换部分
            return DownloadReportVo.builder()
                    .reportContent(MarkdownContentExtractorUtil.extractContentBeforeHeadingInclude(reportContent,replace_title))
                    .build();
        }

        return DownloadReportVo.builder()
                .reportContent(report.getReportContent())
                .reportUrl(report.getUrl())
                .reportName(report.getReportName() + ".pdf")
                .build();
    }

    @Override
    public CheckAiReportCreateVo checkAiReportCreate(CheckAiReportCreateDto checkAiReportCreateDto) {
        try {
            EsCompanyLifeIndex esCompanyLifeIndex = companyLifeIndexService.querySingeCompanyLifeIndexById(checkAiReportCreateDto.getEnterpriseId());
            boolean canCreateReport = (Objects.isNull(esCompanyLifeIndex) || StringUtils.isEmpty(esCompanyLifeIndex.getFinishCalculate()) || !StringUtils.equals("1", esCompanyLifeIndex.getFinishCalculate()));
            log.info("企业{}数据未完成计算无法进行报告计算，请稍后查询", esCompanyLifeIndex.getName());
            return CheckAiReportCreateVo.builder()
                    .canCreateReport(!canCreateReport)
                    .build();

        } catch (Exception e) {
            log.error("校验企业{}数据异常 {}", checkAiReportCreateDto.getEnterpriseId(), ExceptionMessage.getStackTrace(e));
            return CheckAiReportCreateVo.builder()
                    .canCreateReport(false)
                    .build();
        }
    }

    @Override
    public UniAppPushDTO reportPushMessageTest(UniAppPushDTO uniAppPushDTO) {
        AiReport report = super.lambdaQuery()
                .eq(AiReport::getUserId, uniAppPushDTO.getUserId())
                .orderByDesc(AiReport::getCreateTime)
                .last("LIMIT 1")
                .list()
                .stream()
                .findFirst()
                .orElse(null);
        if (null != report){
            uniAppPushDTO.setUserId(report.getUserId());
            uniAppPushDTO.setMessageType(MessageTypeEnum.REPORT);
            uniAppPushDTO.setMessageTitle("AI报告分析完成");
            uniAppPushDTO.setMessageNote(report.getEnterpriseName()+"AI报告分析完成");
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("id", report.getEnterpriseId());
            jsonObject.put("reportCreateTime",report.getCreateTime());
            uniAppPushDTO.setMessageVariable(jsonObject.toJSONString());
            iUniAppPushService.pushMessage(uniAppPushDTO);
        }
        return uniAppPushDTO;
    }


    @Override
    public UniAppPushDTO systemPushMessageTest(UniAppPushDTO uniAppPushDTO) {

        uniAppPushDTO.setMessageType(MessageTypeEnum.SYSTEM);
        uniAppPushDTO.setMessageTitle("查询过的企业计算完成");
        uniAppPushDTO.setMessageNote("南京普睿信自动化科技有限公司" + "查询过的企业计算完成");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id", "469f39a253434b26a503cea77fe6b917");
        uniAppPushDTO.setMessageVariable(jsonObject.toJSONString());
        iUniAppPushService.pushMessage(uniAppPushDTO);
        return uniAppPushDTO;
    }

}
