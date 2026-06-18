package cn.ijiami.job.service.offline;

import cn.ijiami.job.entity.es.EsAppInfo;
import cn.ijiami.job.task.entity.ZySdsCompanyPriority;
import cn.ijiami.job.task.service.IZySdsCompanyPriorityService;
import cn.ijiami.job.task.util.EsUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;

/*** @ClassName AppClassificationCleanService
 * @Description 处理应用分类
 * @Author dds
 * @Date 2025/11/5 16:45
 */
@Slf4j
@Component
public class AppClassificationCleanService {

    @Autowired
    private IZySdsCompanyPriorityService zySdsCompanyPriorityService;

    @Autowired
    private RedissonClient redissonClient;
    // 当前清洗阶段的 key,记录清洗到那个优先级的企业了
    private static final String APP_CLASSIFICATION_CLEAN_KEY = "appcha:clean_app_priority_key";
    // 记录 当前清洗应用 总优先级
    private static final String APP_CLASSIFICATION_CLEAN_SEQUENCE_KEY = "appcha:clean_app_priority_sequence_key";
    // 记录优先级表中，当前最大的id，便于查询
    private static final String APP_CLASSIFICATION_CLEAN_ENTERPRISE_ID = "appcha:clean_app_priority_enterprise_id";

    private final String APP_INDUSTRY_CLEAN_QUEUE = "appcha:economy_industry_app_normal";

    private static final String APP_CLASSIFICATION_CLEAN_QUEUE_KEY = "appcha:app_classification_clean_lock";

    private RBlockingQueue<String> priorityAppQueue;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;


    @PostConstruct
    public void init(){
        priorityAppQueue = redissonClient.getBlockingQueue(APP_INDUSTRY_CLEAN_QUEUE,new StringCodec());
    }


    @Autowired
    private EsUtil esUtil;

    @Scheduled(cron = "0 0/5 * * * ?")
    public void appClassificationClean() {
        Boolean lockResult = redisTemplate.opsForValue().setIfAbsent(APP_CLASSIFICATION_CLEAN_QUEUE_KEY, "1", 4, TimeUnit.SECONDS);
        if (lockResult == null || !lockResult) {
            log.info("没有获取到执行分类清洗的锁");
            return;
        }
        List<EsAppInfo> esAppInfos = getAppClassificationClean();
        if(CollectionUtils.isEmpty(esAppInfos)){
            return;
        }
        log.info("准备处理应用分类 {}", JSON.toJSONString(esAppInfos));
        for(EsAppInfo esAppInfo : esAppInfos){
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("appName", esAppInfo.getName());
            jsonObject.put("appId", esAppInfo.getAppId());
            jsonObject.put("introduction", esAppInfo.getIntroduction());
            priorityAppQueue.add(jsonObject.toJSONString());
        }
    }

    /**
     * 获取需要ai清洗的app
     *
     * @return
     */
    // 配置20执行一次
    public List<EsAppInfo> getAppClassificationClean() {
        // 使用redissonClient 获取APP_CLASSIFICATION_CLEAN_KEY的优先级
        Long priority = redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_KEY).get();
        if (priority == 0) {
            // 设置 APP_CLASSIFICATION_CLEAN_KEY 的值为1
            redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_KEY).set(1);
            priority = 1L;
        }
        // 获取APP_CLASSIFICATION_CLEAN_ENTERPRISE_ID的数据是LONG
        Long registrationDate = redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_ENTERPRISE_ID).get();
        // registrationDate是一个时间戳帮转换成localdatetime
        LocalDateTime enterpriseRegistrationDate = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(registrationDate), java.time.ZoneId.systemDefault());
        log.info("当前的时间：{}", enterpriseRegistrationDate);
        List<ZySdsCompanyPriority> zySdsCompanyPriorities = zySdsCompanyPriorityService.lambdaQuery()
                .eq(ZySdsCompanyPriority::getPriority, priority)
                .gt(ZySdsCompanyPriority::getRegistrationDate, enterpriseRegistrationDate)
                .orderByAsc(ZySdsCompanyPriority::getRegistrationDate)
                .last("limit 100")
                .list();
        Long sequence = redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_SEQUENCE_KEY).get();
        if (CollectionUtils.isEmpty(zySdsCompanyPriorities)) {
            // 先看 当前的 整体优先级是几
            log.info("当前整体优先级：{}", sequence);
            log.info("当前数据优先级：{}", priority);
            switch (sequence.intValue()) {
                case 1:
                    if (priority == 4) {
                        // 整体优先级 升级为2
                        redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_SEQUENCE_KEY).set(2);
                        // 数据优先级，设置为1
                        redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_KEY).set(1);
                        redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_ENTERPRISE_ID).set(0);
                        break;
                    }
                    redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_KEY).set(priority + 1);
                    break;
                case 2:
                    if (priority == 4) {
                        // 整体优先级为3
                        redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_SEQUENCE_KEY).set(3);
                        // 数据优先级，设置为1
                        redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_KEY).set(5);
                        redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_ENTERPRISE_ID).set(0);
                        break;
                    }
                    redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_KEY).set(priority + 1);
                    break;
                case 3:
                    // 升级为4
                    redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_SEQUENCE_KEY).set(4);
                    redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_ENTERPRISE_ID).set(0);
                    break;
                case 4:
                    log.info("已经清洗结束==重置所有信息");
                    redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_KEY).set(5);
                    redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_ENTERPRISE_ID).set(0);
                    break;

            }
            return null;
        }
        // zySdsCompanyPriorities 根据id排序，倒序取出第一条数据
        ZySdsCompanyPriority lastCompanyPriority = zySdsCompanyPriorities.stream()
                .max(Comparator.comparing(ZySdsCompanyPriority::getRegistrationDate))
                .orElse(null);
        long timestamp = lastCompanyPriority.getRegistrationDate().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        // 设置 getRegistrationDate 的值到 APP_CLASSIFICATION_CLEAN_ENTERPRISE_ID 中 是一个localdatetime时间类型
        redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_ENTERPRISE_ID).set(timestamp);

        // 获取 APP_CLASSIFICATION_CLEAN_SEQUENCE_KEY的值

        if (sequence == 0) {
            // 设置 APP_CLASSIFICATION_CLEAN_SEQUENCE_KEY的值为1
            redissonClient.getAtomicLong(APP_CLASSIFICATION_CLEAN_SEQUENCE_KEY).set(1);
            sequence = 1L;
        }
        List<EsAppInfo> allEsAppInfos = new ArrayList<>();
        for (ZySdsCompanyPriority zySdsCompanyPriority : zySdsCompanyPriorities) {
            List<EsAppInfo> esAppInfos = null;
            switch (sequence.intValue()) {
                case 1:
                    esAppInfos = esUtil.queryAppNoIndustry(zySdsCompanyPriority.getId(), true);
                    break;
                case 2:
                    esAppInfos = esUtil.queryAppNoIndustry(zySdsCompanyPriority.getId(), false);
                    // 获取所有的app提交去清洗
                    break;
                case 3:
                    esAppInfos = esUtil.queryAppNoIndustry(zySdsCompanyPriority.getId(), true);
                    // 获取所有的app提交去清洗
                    break;
                case 4:
                    esAppInfos = esUtil.queryAppNoIndustry(zySdsCompanyPriority.getId(), true);
                    // 获取所有的app提交去清洗
                    break;
            }
            // 当数据不为空的情况下，添加到allEsAppInfos中
            if (!CollectionUtils.isEmpty(esAppInfos)) {
                log.info("获取到数据了");
                allEsAppInfos.addAll(esAppInfos);
            }
        }
        return allEsAppInfos;
    }

    // 获取

}