package cn.ijiami.job.task;

import cn.ijiami.job.constant.RedisStrConstant;
import cn.ijiami.job.service.offline.CompanyDigitalAssetOfflineService;
import cn.ijiami.job.service.offline.RelyOnReptileDataIndexCalculationService;
import cn.ijiami.job.task.data.OfflineTask;
import cn.ijiami.job.task.data.enums.PollTaskResult;
import cn.ijiami.job.task.data.enums.TaskStatus;
import cn.ijiami.job.task.data.enums.TaskType;
import cn.ijiami.job.task.entity.LayoutTask;
import cn.ijiami.job.task.service.ILayoutTaskService;
import cn.ijiami.job.util.ExceptionMessage;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;


/**
 * @author syf
 * @date 2025-10-21 16:59
 *
 * 定时任务
 */

@Slf4j
@Component
@ConditionalOnProperty(prefix = "task.offline", name = "enable", havingValue = "true")
public class TimedTask {

    private static final Logger logger = LoggerFactory.getLogger(TimedTask.class);

    @Autowired
    private RelyOnReptileDataIndexCalculationService relyOnReptileDataIndexCalculationService;

    @Autowired
    private CompanyDigitalAssetOfflineService companyDigitalAssetOfflineService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ILayoutTaskService layoutTaskService;

    @Autowired
    private TaskCenterManager taskCenterManager;

    @PostConstruct
    public void init(){
        System.out.println("初始化定时任务");
    }

    /**
     * 每10分钟执行一次   跑前一天的应用增量爬虫离线任务
     */
    @Scheduled(cron = "0 0/10 * * * ?")
    public void runAppIncrementReptileOfflineTask() {
        logger.info("开始执行应用增量爬虫离线任务");
        relyOnReptileDataIndexCalculationService.runAppIncrementReptileOfflineTask();
        logger.info("应用增量爬虫离线任务执行完成");
    }

    /**
     * 每10分钟执行一次    跑前一天的企业增量爬虫离线任务
     */
    @Scheduled(cron = "0 0/10 * * * ?")
    public void runCompanyIncrementReptileOfflineTask() {
        logger.info("开始执行企业增量爬虫离线任务");
        relyOnReptileDataIndexCalculationService.runCompanyIncrementReptileOfflineTask();
        logger.info("企业增量爬虫离线任务执行完成");
    }

    /**
     * 每天凌晨1点执行
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void industryNumberAssetsTask() {
        try {
            Boolean success = redisTemplate.opsForValue()
                    .setIfAbsent(RedisStrConstant.STR_APPCHA_INDUSTRY_NUMBER_ASSETS_TASK_LOCK, "1");
            if (Boolean.TRUE.equals(success)) {
                logger.info("本节点获取到锁，行业下数字资产全量任务开始...");
                try {
                    companyDigitalAssetOfflineService.industryNumberAssetsCount(null);
                } catch (Exception e) {
                    logger.error("行业下数字资产全量任务失败", e);
                } finally {
                    // 正常执行完毕后删除锁
                    redisTemplate.delete(RedisStrConstant.STR_APPCHA_INDUSTRY_NUMBER_ASSETS_TASK_LOCK);
                    logger.info("行业下数字资产全量任务结束，锁已释放。");
                }
            } else {
                logger.info("已有其他节点在执行基于新行业的数据离线计算任务，本节点跳过。");
            }
        } catch (Exception e) {
            logger.error("任务失败", e);
        }
    }

    /**
     * 30s执行一次的定时任务
     */
   /* @Scheduled(cron = "0/55 * * * * ?")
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
        if (CollectionUtils.isEmpty(tasks)) {
            log.info("没有需要轮询可执行的的任务");
            return;
        }
        List<Integer> runTaskIds = new ArrayList<>();
        Map<String, TaskService> taskServiceMap = taskCenterManager.getTaskServiceMap();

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
        if (CollectionUtils.isEmpty(runTaskIds)) {
            log.info("没有需要执行的任务");
            return;
        }
        log.info("任务执行中的数据为: {}", JSON.toJSONString(runTaskIds));
        // 更新任务状态- 为执行中
        layoutTaskService.lambdaUpdate()
                .set(LayoutTask::getTaskStatus, TaskStatus.RUNNING.getStatus())
                .in(LayoutTask::getId, runTaskIds)
                .update();
    }*/

    // 获取需要轮询的任务,进行获取结果

    /**
     * 30s执行一次的定时任务 轮询获取 爬虫任务的结果
     */
    @Scheduled(cron = "0/35 * * * * ?")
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
            if (CollectionUtils.isEmpty(runTasks)) {
                log.info("没有获取到轮询的数据");
                break;
            }
            Map<String, TaskService> taskServiceMap = taskCenterManager.getTaskServiceMap();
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


}
