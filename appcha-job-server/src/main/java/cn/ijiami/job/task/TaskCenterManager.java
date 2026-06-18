package cn.ijiami.job.task;

import cn.ijiami.job.entity.AiReport;
import cn.ijiami.job.entity.enums.ReportStatus;
import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.entity.statistics.EsAppLifeIndex;
import cn.ijiami.job.mapper.AiReportMapper;
import cn.ijiami.job.mq.producer.CompanyTaskProducer;
import cn.ijiami.job.task.config.Constant;
import cn.ijiami.job.task.data.CreateTaskData;
import cn.ijiami.job.task.data.OfflineTask;
import cn.ijiami.job.task.data.TaskLayoutResult;
import cn.ijiami.job.task.data.enums.PollTaskResult;
import cn.ijiami.job.task.data.enums.TaskStatus;
import cn.ijiami.job.task.data.enums.TaskType;
import cn.ijiami.job.task.entity.LayoutTask;
import cn.ijiami.job.task.service.ILayoutTaskService;
import cn.ijiami.job.task.util.EsUtil;
import cn.ijiami.job.util.ExceptionMessage;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/*** @ClassName TaskManager
 * @Description 任务管理中心
 * @Author dds
 * @Date 2025/7/23 17:02
 */
@Slf4j
@Component
public class TaskCenterManager {

    //任务数据处理
    @Autowired
    private ILayoutTaskService layoutTaskService;
    // 处理器
    private Map<String, TaskService> taskServiceMap = new ConcurrentHashMap<>();

    @Autowired
    private EsUtil esUtil;

    @Autowired
    private CompanyTaskProducer companyTaskProducer;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    // Jumping prefix
    private final String JUMPING_PREFIX = "appcha_jumping:";
    // Exposure optimization
    private final String JUMPING_EXPOSURE_OPTIMIZATION_PREFIX = "appcha_exposure_optimization_jumping:";

    private final String AI_TASK_PREFIX = "appcha:ai_task";

    @Autowired
    private AiReportMapper aiReportMapper;

    // 发送kafka-通知ai服务进行-执行

    public Map<String, TaskService> getTaskServiceMap() {
        return taskServiceMap;
    }


    public void registerTaskService(TaskService taskService) {
        taskServiceMap.put(taskService.queryInstruction(), taskService);
    }

    /**
     * 创建曝光的任务
     *
     * @param enterpriseIds
     */
    public void createExposureTask(Set<String> enterpriseIds, Long aiReportId) {
        // 创建一个ai整体任务的父类
        // 构造任务的实体
        LayoutTask layoutTask = LayoutTask.builder()
                .taskInstruction(Constant.COMPANY_GROUP_FINISH_AFTER)
                .taskBusinessCode(aiReportId + "")
                // 默认设置状态为初始化
                .taskStatus(TaskStatus.RUNNING)
                .pollTaskResult(PollTaskResult.NO_POLL)
                .taskType(TaskType.GLOBAL)
                .build();
        layoutTaskService.save(layoutTask);


        List<CreateTaskData> taskLayouts = enterpriseIds.stream().map(enterpriseId -> {
            EsCompanyInfo esCompanyInfo = esUtil.queryCompany(enterpriseId);
            return CreateTaskData.builder()
                    .parentTaskId(layoutTask.getId())
                    .esCompanyInfo(esCompanyInfo)
                    .build();
        }).collect(Collectors.toList());

        for (CreateTaskData taskLayout : taskLayouts) {
            // 创建- 爬虫采集的任务
            // 查询任务 如果存在则不创建
            LayoutTask SonlayoutTask = layoutTaskService.lambdaQuery()
                    .eq(LayoutTask::getTaskBusinessCode, taskLayout.getEsCompanyInfo().getId())
                    .eq(LayoutTask::getTaskType, TaskType.GLOBAL.getStatus())
                    .last("limit 1").one();
            if (Objects.nonNull(SonlayoutTask)) {
                // 判断layoutTask的创建时间 > 1天
                if (!SonlayoutTask.getCreateTime().isBefore(LocalDateTime.now().minusDays(1))) {
                    // 直接设置
                    continue;
                }
            }
            // 创建子任务
            taskServiceMap.get(Constant.COMPANY_GROUP_FINISH_AFTER).createTask(taskLayout);
            // 创建爬虫任务
            //createTask(taskLayout.getEsCompanyInfo().getId());

            // 获取需要清洗的数据
            EsCompanyInfo esCompanyInfo = esUtil.queryCompany(taskLayout.getEsCompanyInfo().getId());
            List<EsAppLifeIndex> esAppInfos = esUtil.queryAppByCompanyCleanData(taskLayout.getEsCompanyInfo().getId());

            CreateTaskData createTaskData = CreateTaskData.builder()
                    .cleanAppInfoList(esAppInfos)
                    .esCompanyInfo(esCompanyInfo)
                    .parentTaskId(layoutTask.getId())
                    .build();
            // 新增抓取评论
            taskServiceMap.get(Constant.APP_COMMENT_GRAB).createTask(createTaskData);
            // 新增抓取曝光
            taskServiceMap.get(Constant.APP_INDEX_GRAB).createTask(createTaskData);
        }
    }


    /**
     * 基于公司id- 创建需要前置清洗的任务 1000 * 60 * 60 * 24 * 15 15天执行一次
     *
     * @param companyId 公司id
     */
    public void createTask(String companyId) {
        String nowTime = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        // 使用redisTemplate 的setnx命令进行存数据
        Boolean result = redisTemplate.opsForValue().setIfAbsent(JUMPING_PREFIX + companyId, nowTime, 60 * 60 * 24 * 15, TimeUnit.SECONDS);

        if (Objects.isNull(result) || !result) {
            // 睡眠4s
            try {
                Thread.sleep(1000 * 3);
                // 查询 主任务id信息
                LayoutTask layoutTask = layoutTaskService.lambdaQuery()
                        .eq(LayoutTask::getTaskBusinessCode, companyId)
                        .eq(LayoutTask::getTaskType, TaskType.GLOBAL.getStatus())
                        .last("limit 1").one();
                if (Objects.nonNull(layoutTask)) {
                    // 判断layoutTask的创建时间 > 1天
                    if (!layoutTask.getCreateTime().isBefore(LocalDateTime.now().minusDays(1))) {
                        return;
                    }
                }
            } catch (Exception e) {
                log.error("睡眠出现异常");
            }
        }

        // 查询出公司的主要信息
        EsCompanyInfo esCompanyInfo = esUtil.queryCompany(companyId);

        // 构造任务的实体
        LayoutTask layoutTask = LayoutTask.builder()
                .taskInstruction(Constant.ALL_TASK)
                .taskBusinessCode(esCompanyInfo.getId())
                // 默认设置状态为初始化
                .taskStatus(TaskStatus.INIT)
                .pollTaskResult(PollTaskResult.NO_POLL)
                .taskType(TaskType.GLOBAL)
                .build();
        // 进行保存
        layoutTaskService.save(layoutTask);

        // 获取需要清洗的数据
        List<EsAppLifeIndex> esAppInfos = esUtil.queryAppByCompanyCleanData(companyId);

        CreateTaskData createTaskData = CreateTaskData.builder()
                .cleanAppInfoList(esAppInfos)
                .esCompanyInfo(esCompanyInfo)
                .parentTaskId(layoutTask.getId())
                .build();
        // 创建任务
        taskServiceMap.forEach((instruction, taskService) -> {
            // 判断是不是插队任务
            if (!taskService.isJumpTask()) {
                return;
            }
            taskService.createTask(createTaskData);
        });
    }

    /**
     * 更新任务状态
     *
     * @param businessCode
     * @param command
     */
    public void updateLayoutTaskByBusinessCode(String businessCode, String command) {
        layoutTaskService.lambdaUpdate().set(LayoutTask::getTaskStatus, TaskStatus.SUCCESS)
                .eq(LayoutTask::getTaskBusinessCode, businessCode)
                .eq(LayoutTask::getTaskInstruction, command)
                .eq(LayoutTask::getTaskType, TaskType.SUB.getStatus())
                .update();
    }

    /**
     * 遍历父级别的任务
     */
    // 配置 1分钟执行一次
    @Scheduled(cron = "0 0/1 * * * ?")
    public void traverseTaskParentStatus() {
        // 查询出父亲节点的LayoutTask
        List<LayoutTask> layoutTasks = layoutTaskService.lambdaQuery()
                .eq(LayoutTask::getTaskType, TaskType.GLOBAL.getStatus())
                .eq(LayoutTask::getTaskStatus, TaskStatus.RUNNING)
                .eq(LayoutTask::getTaskInstruction, Constant.COMPANY_GROUP_FINISH_AFTER)
                .list();

        if(CollectionUtils.isEmpty(layoutTasks)){
            return;
        }

        // layoutTasks 中基于id转为map
        Map<Integer, LayoutTask> layoutTasksMap = layoutTasks.stream().collect(Collectors.toMap(LayoutTask::getId, item -> item));

        // 获取到 layoutTasks中的id
        List<Integer> parentTaskIds = layoutTasks.stream().map(LayoutTask::getId).collect(Collectors.toList());

        // 查询出父亲节点的子节点
        List<LayoutTask> subLayoutTasks = layoutTaskService.lambdaQuery()
                .in(LayoutTask::getParentTaskId, parentTaskIds)
                .eq(LayoutTask::getTaskInstruction, Constant.COMPANY_GROUP_FINISH_AFTER)
                .eq(LayoutTask::getTaskType, TaskType.SUB.getStatus())
                .list();
        // subLayoutTasks 中根据 parentTaskId进行分组
        Map<Integer, List<LayoutTask>> subLayoutTasksMap = subLayoutTasks.stream().collect(Collectors.groupingBy(LayoutTask::getParentTaskId));
        subLayoutTasksMap.forEach((parentTaskId, subLayoutTaskList) -> {
            // 判断subLayoutTaskList中是否存在，不是执行成功的状态
            Optional<LayoutTask> notSuccessLayoutTask = subLayoutTaskList
                    .stream()
                    .filter(item -> !item.getTaskStatus().equals(TaskStatus.SUCCESS))
                    .findFirst();
            if (notSuccessLayoutTask.isPresent()) {
                // 存在，则进行跳过
                return;
            }
            // 修改父亲节点状态为suss
            layoutTaskService.lambdaUpdate()
                    .eq(LayoutTask::getId, parentTaskId)
                    .eq(LayoutTask::getTaskInstruction, Constant.COMPANY_GROUP_FINISH_AFTER)
                    .set(LayoutTask::getTaskStatus, TaskStatus.SUCCESS)
                    .update();
            // TODO 通知离线任务已经计算完了。
            LayoutTask parentLayoutTask = layoutTasksMap.get(parentTaskId);
            parentLayoutTask.setTaskStatus(TaskStatus.SUCCESS);
            // 基于报告id 查询ai报告
            AiReport aiReport = aiReportMapper.selectById(parentLayoutTask.getTaskBusinessCode());
            if(!aiReport.getStatus().equals(ReportStatus.DATA_PREPARATION)){
                return;
            }
            aiReport.setStatus(ReportStatus.INITIALIZATION);
            // 更新ai报告,准备允许生成报告
            aiReportMapper.updateById(aiReport);
        });
    }

    // 新增yig

    /**
     * 创建企业曝光任务的创建
     *
     * @param companyId
     */
    public void createExposureOptimization(String companyId) {
        // 获取当前时间 年月日时分秒
        String nowTime = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        Boolean result = redisTemplate.opsForValue().setIfAbsent(JUMPING_EXPOSURE_OPTIMIZATION_PREFIX + companyId, nowTime, 10, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(result)) {
            log.info("创建曝光任务跳过");
            return;
        }
        EsCompanyInfo esCompanyInfo = esUtil.queryCompany(companyId);
        // 查询曝光任务
        CreateTaskData createTaskData = CreateTaskData.builder()
                .esCompanyInfo(esCompanyInfo)
                .build();
        // 创建曝光任务抓取
        taskServiceMap.get(Constant.APP_INDEX_GRAB).createTask(createTaskData);
    }

    // 创建 等待计算完成后发短信的任务=业务id为企业id在 run log中存下来 用户id-用作发短信
    public void createEnterpriseFinishAfterTask(String companyId, Long userId) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("userId", userId);
        CreateTaskData createTaskData = CreateTaskData.builder()
                .esCompanyInfo(esUtil.queryCompany(companyId))
                .otherData(jsonObject)
                .build();
        taskServiceMap.get(Constant.COMPANY_FINISH_AFTER).createTask(createTaskData);
    }

    /**
     * 创建 抓取企业基础任务 - 团队信息,法律风险信息
     *
     * @param dto
     */
    public void createAiEnterpriseBaseTask(JSONObject dto) {
        // AI_TASK_PREFIX
        String nowTime = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String companyId = dto.getString("companyId");
        Boolean result = redisTemplate.opsForValue().setIfAbsent(AI_TASK_PREFIX + companyId, nowTime, 10, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(result)) {
            log.info("ai法律风险等任务已经创建请稍后 {}", companyId);
            return;
        }
        EsCompanyInfo esCompanyInfo = esUtil.queryCompany(companyId);
        // 查询曝光任务
        CreateTaskData createTaskData = CreateTaskData.builder()
                .esCompanyInfo(esCompanyInfo)
                .otherData(dto)
                .build();
        // 创建曝光任务抓取
        taskServiceMap.get(Constant.AI_DATA_SEARCH).createTask(createTaskData);
    }

    /**
     * 30s执行一次的定时任务
     */
    // 修改 3分钟定时任务执行一次
    @Scheduled(cron = "0 0/3 * * * ?")
    public void runTask() {
        // 使用redisTemplate 的setnx命令进行存数据
        Boolean result = redisTemplate.opsForValue().setIfAbsent("run_task_poll", "1", 10, TimeUnit.SECONDS);

        if (Objects.isNull(result) || !result) {
            return;
        }
        List<LayoutTask> tasks = layoutTaskService
                .lambdaQuery()
                .eq(LayoutTask::getTaskStatus, TaskStatus.INIT.getStatus())
                // 新增条件, parentTaskId不为空
                .eq(LayoutTask::getTaskType, TaskType.SUB.getStatus())
                .orderByAsc(LayoutTask::getId)
                .last("limit 100")
                .list();
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(tasks)) {
            log.info("没有需要轮询可执行的的任务");
            return;
        }
        List<Integer> runTaskIds = new ArrayList<>();

        for (LayoutTask task : tasks) {
            TaskService taskService = taskServiceMap.get(task.getTaskInstruction());
            OfflineTask offlineTask = OfflineTask.builder()
                    .taskId(task.getId())
                    .parentTaskId(task.getParentTaskId())
                    .taskInstruction(task.getTaskInstruction())
                    .log(task.getRunLog())
                    .taskBusinessCode(task.getTaskBusinessCode())
                    .build();
            try {
                if (!taskService.runBeforeTask(offlineTask)) {
                    offlineTask.setRunStatus(Boolean.TRUE);
                    // 说明不需要执行，那进行通知
                    taskService.notifyTask(offlineTask);
                    continue;
                }
                // 执行任务
                taskService.runTask(offlineTask);
                runTaskIds.add(task.getId());
            } catch (Exception e) {
                log.error("任务执行异常:的指令 {},异常信息 {}", task.getTaskInstruction(), e.getMessage());
            }
        }
        // 获取出tasks中的id
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(runTaskIds)) {
            log.info("没有需要执行的任务");
            return;
        }
        log.info("任务执行中的数据为: {}", JSON.toJSONString(runTaskIds));
        // 更新任务状态- 为执行中
        layoutTaskService.lambdaUpdate()
                .set(LayoutTask::getTaskStatus, TaskStatus.RUNNING.getStatus())
                .in(LayoutTask::getId, runTaskIds)
                .update();
    }

    // 获取需要轮询的任务,进行获取结果

    /**
     * 30s执行一次的定时任务 轮询获取 爬虫任务的结果
     */
    //@Scheduled(cron = "0/35 * * * * ?")
    public void queryPollResultTask() {

        Boolean result = redisTemplate.opsForValue().setIfAbsent("query_task_poll", "1", 10, TimeUnit.SECONDS);

        if (Objects.isNull(result) || !result) {
            return;
        }

        for (int i = 0; i < 10; i++) {
            IPage<LayoutTask> invoicesIPage = layoutTaskService
                    .lambdaQuery()
                    .eq(LayoutTask::getPollTaskResult, PollTaskResult.POLL.getStatus())
                    .eq(LayoutTask::getTaskStatus, TaskStatus.RUNNING.getStatus())
                    .eq(LayoutTask::getTaskType, TaskType.SUB.getStatus())
                    .orderByAsc(LayoutTask::getId)
                    .page(new Page<>(i, 100));
            List<LayoutTask> runTasks = invoicesIPage.getRecords();
            if (org.apache.commons.collections4.CollectionUtils.isEmpty(runTasks)) {
                log.info("没有获取到轮询的数据");
                break;
            }
            for (LayoutTask task : runTasks) {
                TaskService taskService = taskServiceMap.get(task.getTaskInstruction());
                OfflineTask offlineTask = OfflineTask.builder()
                        .taskId(task.getId())
                        .parentTaskId(task.getParentTaskId())
                        .taskBusinessCode(task.getTaskBusinessCode())
                        .log(task.getRunLog())
                        .build();
                try {
                    taskService.runAfterTask(offlineTask);
                } catch (Exception e) {
                    log.error("执行轮询任务失败：{}", ExceptionMessage.getStackTrace(e));
                }
            }

        }

    }

    /**
     * 创建AI报告任务
     *
     * @param dto
     */
    public void createAiReportContent(JSONObject dto) {
        CreateTaskData createTaskData = CreateTaskData.builder()
                .otherData(dto)
                .build();
        taskServiceMap.get(Constant.START_AI_REPORT_CREATE).createTask(createTaskData);
    }

    /**
     * 基于公司id- 创建需要前置清洗的任务 1000 * 60 * 60 * 24 * 15 15天执行一次
     *
     * @param companyId 公司id
     */
    public void createTaskV1(String companyId) {
        LayoutTask layoutTaskOld = layoutTaskService.lambdaQuery()
                .eq(LayoutTask::getTaskBusinessCode, companyId)
                .eq(LayoutTask::getTaskType, TaskType.GLOBAL.getStatus()).last("limit 1").one();
        // 查询出公司的主要信息
        EsCompanyInfo esCompanyInfo = esUtil.queryCompany(companyId);
        LayoutTask layoutTask = layoutTaskOld;
        Set<String> retryCreateTaskInstruction = new HashSet<>();
        if (Objects.isNull(layoutTaskOld)) {
            // 构造任务的实体
            layoutTask = LayoutTask.builder()
                    .taskInstruction(Constant.ALL_TASK)
                    .taskBusinessCode(esCompanyInfo.getId())
                    // 默认设置状态为初始化
                    .taskStatus(TaskStatus.INIT)
                    .pollTaskResult(PollTaskResult.NO_POLL)
                    .taskType(TaskType.GLOBAL)
                    .build();
            // 进行保存
            layoutTaskService.save(layoutTask);
            retryCreateTaskInstruction.addAll(taskServiceMap.keySet());
        } else {
            List<LayoutTask> layoutTaskList = layoutTaskService.lambdaQuery()
                    .eq(LayoutTask::getParentTaskId, layoutTask.getId())
                    .eq(LayoutTask::getTaskType, TaskType.SUB.getStatus()).list();
            // 获取当前任务中的所有指令
            Set<String> taskInstructionSet = layoutTaskList.stream().map(layoutTasks -> layoutTasks.getTaskInstruction()).collect(Collectors.toSet());
            // 哦按段
            for (String taskInstruction : taskServiceMap.keySet()) {
                if (taskInstructionSet.contains(taskInstruction)) {
                    continue;
                }
                retryCreateTaskInstruction.add(taskInstruction);
            }
        }

        // 获取需要清洗的数据
        List<EsAppLifeIndex> esAppInfos = esUtil.queryAppByCompanyCleanData(companyId);

        CreateTaskData createTaskData = CreateTaskData.builder()
                .cleanAppInfoList(esAppInfos)
                .esCompanyInfo(esCompanyInfo)
                .parentTaskId(layoutTask.getId())
                .build();
        /**
         * 循环创建任务
         */
        for (String taskInstruction : retryCreateTaskInstruction) {
            taskServiceMap.get(taskInstruction).createTask(createTaskData);
        }
    }


    /**
     * 启动任务-- 处理回调的各个节点
     *
     * @param taskLayoutResult
     */
    public void startCompanyTask(TaskLayoutResult taskLayoutResult) {
        switch (taskLayoutResult.getInstruction()) {
            case Constant.APP_INDUSTRY_CLEAN:
                if (checkAppTaskFinish(taskLayoutResult, Constant.ENTERPRISE_INDUSTRY_CLEAN) && checkAppTaskFinish(taskLayoutResult, Constant.APP_INDUSTRY_CLEAN)) {
                    LayoutTask task = layoutTaskService
                            .lambdaQuery()
                            .eq(LayoutTask::getId, taskLayoutResult.getParentId()).one();
                    companyTaskCount(task.getTaskBusinessCode());
                    // finishAllTask(taskLayoutResult.getParentId());
                }
                break;
            case Constant.ENTERPRISE_INDUSTRY_CLEAN:
                if (checkAppTaskFinish(taskLayoutResult, Constant.APP_INDUSTRY_CLEAN)) {
                    companyTaskCount(taskLayoutResult.getBusinessCode());
                    // finishAllTask(taskLayoutResult.getParentId());
                }
                break;
            case Constant.CHECK_COMPANY_INDUSTRY:
                // 把企业行业清洗激活
                taskServiceMap.get(Constant.ENTERPRISE_INDUSTRY_CLEAN).activeTask(taskLayoutResult.getParentId());
                break;
            case Constant.APP_INDEX_GRAB:
                /*if (Objects.isNull(taskLayoutResult.getParentId())) {
                    log.info("是单独插队不需要进行离线任务-{}", taskLayoutResult.getBusinessCode());
                    break;
                }
                companyTaskCount(taskLayoutResult.getBusinessCode());*/
                break;
            case Constant.AI_DATA_SEARCH:
                break;
            case Constant.COMPANY_FINISH_AFTER:
                break;
            default:
                companyTaskCount(taskLayoutResult.getBusinessCode());
        }
    }

    private void finishAllTask(Integer parentTaskId) {
        layoutTaskService.lambdaUpdate()
                .set(LayoutTask::getTaskStatus, TaskStatus.SUCCESS.getStatus())
                .eq(LayoutTask::getId, parentTaskId)
                .update();
    }

    /**
     * 进行计算
     *
     * @param companyCode
     */
    private void companyTaskCount(String companyCode) {
        log.info("进行离线任务计算的企业id-{}", companyCode);
        // 睡眠2s-之后再执行
        try {
            Thread.sleep(1000 * 20);
        } catch (InterruptedException e) {
            log.error("线程睡眠异常", ExceptionMessage.getStackTrace(e));
        }
        companyTaskProducer.sendPriorityTask(companyCode);
    }

    /**
     * @param taskLayoutResult
     * @return 返回 true 表示可以启动任务,返回 false 表示任务不能启动
     */
    private Boolean checkAppTaskFinish(TaskLayoutResult taskLayoutResult, String taskInstruction) {
        LayoutTask layoutTask = layoutTaskService.lambdaQuery()
                .eq(LayoutTask::getTaskInstruction, taskInstruction)
                .eq(LayoutTask::getParentTaskId, taskLayoutResult.getParentId())
                .eq(LayoutTask::getTaskStatus, TaskStatus.RUNNING)
                .last("limit 1").one();
        log.info("校验是否允许发起离线任务计算的数据为：{} 结果为 {}", JSON.toJSONString(taskLayoutResult), Objects.isNull(layoutTask));
        return Objects.isNull(layoutTask);
    }


}

