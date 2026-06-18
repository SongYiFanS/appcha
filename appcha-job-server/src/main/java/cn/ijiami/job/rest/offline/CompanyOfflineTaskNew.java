package cn.ijiami.job.rest.offline;

import cn.ijiami.job.constant.RedisStrConstant;
import cn.ijiami.job.service.offline.CompanyDigitalAssetOfflineService;
import cn.ijiami.job.service.offline.CompanyJumpService;
import cn.ijiami.job.service.offline.CompanyOfflineServiceNew;
import cn.ijiami.job.service.offline.RepresentativeAppService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;

/**
 * @author syf
 * @date 2025-8-26 15:38
 */

@Api(tags = "数字资产企业离线任务-新")
@EnableScheduling
@RestController
@RequestMapping("/company-offline-task-new/v1")
public class CompanyOfflineTaskNew {

    private static final Logger logger = LoggerFactory.getLogger(CompanyOfflineTaskNew.class);

    @Autowired
    private CompanyDigitalAssetOfflineService companyDigitalAssetOfflineService;

    @Autowired
    private CompanyOfflineServiceNew companyOfflineServiceNew;

    @Autowired
    private OfflineTaskProducer offlineTaskProducer;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private CompanyJumpService companyJumpService;

    @Autowired
    private RepresentativeAppService representativeAppService;

    @ApiOperation(value = "根据企业id执行插队离线任务", notes = "根据企业id执行插队离线任务")
    @RequestMapping(value = "/executeOfflineByCompanyId/{companyId}", method = RequestMethod.GET)
    public void executeOfflineByCompanyId(@PathVariable("companyId") String companyId) throws Exception {
        companyJumpService.jumpCompanyOfflineTaskStart(companyId);
    }


    /**
     * TODO 等待后续定时任务排版，此任务跟其他任务不冲突，可全量跑一次，后续基于行业id增量跑
     */
    @ApiOperation(value = "定时统计行业下数字资产数", notes = "定时统计行业下数字资产数")
    @RequestMapping(value = "/industryNumberAssets", method = RequestMethod.GET)
    public void industryNumberAssets() {
        try {
            logger.info("-------------行业下数字资产全量任务开始------------");
            companyDigitalAssetOfflineService.industryNumberAssetsCount(null);
            logger.info("-------------行业下数字资产全量任务结束------------");
        } catch (Exception e) {
            logger.error("任务失败", e);
        }
    }

    /**
     * TODO 等待后续定时任务排版，此任务跟其他任务不冲突，可全量跑一次
     */
    @ApiOperation(value = "应用没有企业离线任务", notes = "应用没有企业离线任务")
    @RequestMapping(value = "/appNoCompany/start", method = RequestMethod.GET)
    public void appNoCompanyOfflineTask() {
        try {
            Boolean success = redisTemplate.opsForValue()
                    .setIfAbsent(RedisStrConstant.STR_APPCHA_APP_NO_COMPANY_OFFLINE_TASK_LOCK, "1");
            if (Boolean.TRUE.equals(success)) {
                logger.info("本节点获取到锁，开始执行应用没有企业离线任务...");
                logger.info("-------------应用没有企业离线任务开始------------");
                companyOfflineServiceNew.appNoCompanyOfflineTask();
                logger.info("-------------应用没有企业离线任务完成------------");
                // 正常执行完毕后删除锁
                redisTemplate.delete(RedisStrConstant.STR_APPCHA_APP_NO_COMPANY_OFFLINE_TASK_LOCK);
                logger.info("行应用没有企业离线任务结束，锁已释放。");
            }
        } catch (Exception e) {
            logger.error("应用没有企业离线任务失败", e);
        }
    }

    @ApiOperation(value = "应用查任务接口-全量数据初始化", notes = "应用查任务接口-全量数据初始化")
    @RequestMapping(value = "/offlineTask", method = RequestMethod.GET)
    public void fullDataInitialization() {
        try {
//            redisTemplate.delete(RedisStrConstant.STR_APPCHA_APPNAME_NUM_MAP);
            redisTemplate.opsForValue().set(RedisStrConstant.STR_APPCHA_APPNAME_OFFLINE_TASK, "0");
            logger.info("-------------全量数据初始化开始------------");
            companyOfflineServiceNew.offlineTask();
            logger.info("-------------全量数据初始化结束------------");
            redisTemplate.opsForValue().set(RedisStrConstant.STR_APPCHA_APPNAME_OFFLINE_TASK, "1");
        } catch (Exception e) {
            logger.error("任务失败", e);
        }
    }

    @ApiOperation(value = "离线任务生产者---发送所有企业ID到Redis", notes = "离线任务生产者---发送所有企业ID到Redis")
    @RequestMapping(value = "/sendOfflineTask", method = RequestMethod.GET)
    public void sendOfflineTask() {
//        redisTemplate.delete(RedisStrConstant.STR_APPCHA_APPNAME_NUM_MAP);
        offlineTaskProducer.runProducerJob();
    }

    //@Scheduled(cron = "0 0/10 * * * ?")
    @ApiOperation(value = "基于新行业的数据离线计算任务", notes = "基于新行业的数据离线计算任务")
    @RequestMapping(value = "/industryOfflineTask", method = RequestMethod.GET)
    public void industryOfflineTask() {
        try {
            /*boolean done = kafkaOffsetChecker.allMessagesConsumed("offline_company_topic");
            if (done){

            }*/
            // 加锁
            Boolean success = redisTemplate.opsForValue()
                    .setIfAbsent(RedisStrConstant.STR_APPCHA_INDUSTRY_OFFLINE_LOCK, "1");
            if (Boolean.TRUE.equals(success)) {
                logger.info("本节点获取到锁，开始执行基于新行业的数据离线计算任务...");
                try {
                    companyOfflineServiceNew.industryOfflineTask();
                } catch (Exception e) {
                    logger.error("执行基于新行业的数据离线计算任务失败", e);
                } finally {
                    // 正常执行完毕后删除锁
                    redisTemplate.delete(RedisStrConstant.STR_APPCHA_INDUSTRY_OFFLINE_LOCK);
                    logger.info("执行基于新行业的数据离线计算任务完毕，锁已释放。");
                }
            } else {
                logger.info("已有其他节点在执行基于新行业的数据离线计算任务，本节点跳过。");
            }
        } catch (Exception e) {
            logger.error("基于新行业的数据离线计算任务失败", e);
        }
    }


    @ApiOperation(value = "根据企业id找代表性应用离线任务", notes = "根据企业id找代表性应用离线任务")
    @RequestMapping(value = "/representativeAppTask", method = RequestMethod.GET)
    public void representativeAppTask(){
        representativeAppService.representativeAppTaskStart();
    }

    /**
     * 根据企业id列表进行离线任务计算
     */
    @PostConstruct
    public void offlineTaskByCompanyIds() {
        new Thread(() -> {
            try {
                companyOfflineServiceNew.offlineTaskByCompanyIds();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, "offline-task-company-thread").start();
    }


}
