package cn.ijiami.job.kafka;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cn.ijiami.job.constant.RedisStrConstant;
import cn.ijiami.job.entity.doris.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;

import cn.ijiami.job.writer.DorisJdbcWriter;

@Component
@ConditionalOnProperty(prefix = "listener.kafka", name = "enable", havingValue = "true")
public class ConsumerCommentData {
	
    private static final Logger logger = LoggerFactory.getLogger(ConsumerCommentData.class);
    
    @Autowired
    private DorisJdbcWriter dorisJdbcWriter;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @KafkaListener(topics = "ods_masp_channel_comment", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void appChannelCommentBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<AppChannelComment> appChannelCommentList = new CopyOnWriteArrayList<>();
        List<AppChannelOnlyComment> appChannelOnlyCommentList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String appInfoJson = record.value().toString();
                AppChannelComment appChannelComment = JSON.parseObject(appInfoJson, AppChannelComment.class);
                appChannelCommentList.add(appChannelComment);

                AppChannelOnlyComment appChannelOnlyComment = new AppChannelOnlyComment();
                BeanUtils.copyProperties(appChannelComment,appChannelOnlyComment);
                LocalDateTime localDateTime = appChannelComment.getSpiderTime();
                int year = localDateTime.getYear();
                int month = localDateTime.getMonthValue();
                appChannelOnlyComment.setYear(year);
                appChannelOnlyComment.setMonth(month);
                appChannelOnlyCommentList.add(appChannelOnlyComment);

                if (isWithinLastSixMonths(appChannelOnlyComment.getYear(),appChannelOnlyComment.getMonth())){
                    addAppRedis(appChannelOnlyComment.getArmpAppId(),"1");
                }

            } catch (Exception e) {
                logger.error("Exception " + e.getMessage() + record.value().toString());
                e.printStackTrace();
            }
        });
        dorisJdbcWriter.batchInsert(appChannelCommentList);
        dorisJdbcWriter.batchInsert(appChannelOnlyCommentList);
        appChannelCommentList.clear();
        appChannelOnlyCommentList.clear();
        ack.acknowledge();
    }


    @KafkaListener(topics = "ods_masp_channel_comment_36", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void appChannelCommentDetailBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<AppChannelCommentDetail> appChannelCommentDetailList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentSummary> appChannelCommentSummaryList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentMonthSummary> appChannelCommentMonthSummaryList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String appInfoJson = record.value().toString();
                AppChannelCommentDetail appChannelCommentDetail = JSON.parseObject(appInfoJson, AppChannelCommentDetail.class);
                appChannelCommentDetailList.add(appChannelCommentDetail);

                AppChannelCommentSummary appChannelCommentSummary = new AppChannelCommentSummary();
                appChannelCommentSummary.setArmpAppId(appChannelCommentDetail.getArmpAppId());
                appChannelCommentSummary.setTotalCommentNumber(1L);

                AppChannelCommentMonthSummary appChannelCommentMonthSummary = new AppChannelCommentMonthSummary();
                appChannelCommentMonthSummary.setArmpAppId(appChannelCommentDetail.getArmpAppId());
                LocalDateTime localDateTime = appChannelCommentDetail.getCommentTime();
                int year = localDateTime.getYear();
                int month = localDateTime.getMonthValue();
                appChannelCommentMonthSummary.setMonth(month);
                appChannelCommentMonthSummary.setYear(year);
                appChannelCommentMonthSummary.setTotalCommentNumber(1L);

                if(StringUtils.isNotEmpty(appChannelCommentDetail.getCommentScore())){
                    Pattern pattern = Pattern.compile("\\d+");
                    Matcher matcher = pattern.matcher(appChannelCommentDetail.getCommentScore());
                    if (matcher.find()) {
                        String firstNumberStr = matcher.group();
                        int firstNumber = Integer.parseInt(firstNumberStr);
                        if(firstNumber <= 2){
                            appChannelCommentSummary.setTotalBadComment(1L);
                            appChannelCommentMonthSummary.setTotalBadComment(1L);
                        }else {
                            appChannelCommentSummary.setTotalBadComment(0L);
                            appChannelCommentMonthSummary.setTotalBadComment(0L);
                        }
                    }

                }
                appChannelCommentSummaryList.add(appChannelCommentSummary);
                appChannelCommentMonthSummaryList.add(appChannelCommentMonthSummary);

                // 记录哪些app的评论发生了变化，方便做每日增量更新
                redisTemplate.opsForSet().add("appcha:app-channel-comment", appChannelCommentDetail.getArmpAppId());
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage());
            }
            
        });
        dorisJdbcWriter.batchInsert(appChannelCommentDetailList);
        dorisJdbcWriter.batchInsert(appChannelCommentSummaryList);
        dorisJdbcWriter.batchInsert(appChannelCommentMonthSummaryList);

        appChannelCommentDetailList.clear();
        appChannelCommentSummaryList.clear();
        appChannelCommentMonthSummaryList.clear();
        ack.acknowledge();
    }


    @KafkaListener(topics = "ods_masp_channel_comment_1", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void appChannelApplicationTreasureCommentBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<AppChannelApplicationTreasureComment> appChannelApplicationTreasureCommentList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentSummary> appChannelCommentSummaryList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentMonthSummary> appChannelCommentMonthSummaryList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String appInfoJson = record.value().toString();
                AppChannelApplicationTreasureComment appChannelApplicationTreasureComment = JSON.parseObject(appInfoJson, AppChannelApplicationTreasureComment.class);
                appChannelApplicationTreasureCommentList.add(appChannelApplicationTreasureComment);

                AppChannelCommentSummary appChannelCommentSummary = new AppChannelCommentSummary();
                appChannelCommentSummary.setArmpAppId(appChannelApplicationTreasureComment.getArmpAppId());
                appChannelCommentSummary.setTotalCommentNumber(1L);

                AppChannelCommentMonthSummary appChannelCommentMonthSummary = new AppChannelCommentMonthSummary();
                appChannelCommentMonthSummary.setArmpAppId(appChannelApplicationTreasureComment.getArmpAppId());
                LocalDateTime localDateTime = appChannelApplicationTreasureComment.getCommentTime();
                int year = localDateTime.getYear();
                int month = localDateTime.getMonthValue();
                appChannelCommentMonthSummary.setMonth(month);
                appChannelCommentMonthSummary.setYear(year);
                appChannelCommentMonthSummary.setTotalCommentNumber(1L);

                if(StringUtils.isNotEmpty(appChannelApplicationTreasureComment.getCommentScore())){
                    Pattern pattern = Pattern.compile("\\d+");
                    Matcher matcher = pattern.matcher(appChannelApplicationTreasureComment.getCommentScore());
                    if (matcher.find()) {
                        String firstNumberStr = matcher.group();
                        int firstNumber = Integer.parseInt(firstNumberStr);
                        if(firstNumber <= 2){
                            appChannelCommentSummary.setTotalBadComment(1L);
                            appChannelCommentMonthSummary.setTotalBadComment(1L);
                        }else {
                            appChannelCommentSummary.setTotalBadComment(0L);
                            appChannelCommentMonthSummary.setTotalBadComment(0L);
                        }
                    }

                }
                appChannelCommentSummaryList.add(appChannelCommentSummary);
                appChannelCommentMonthSummaryList.add(appChannelCommentMonthSummary);

                // 记录哪些app的评论发生了变化，方便做每日增量更新
                redisTemplate.opsForSet().add("appcha:app-channel-comment", appChannelApplicationTreasureComment.getArmpAppId());
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage());
            }

        });
        dorisJdbcWriter.batchInsert(appChannelApplicationTreasureCommentList);
        dorisJdbcWriter.batchInsert(appChannelCommentSummaryList);
        dorisJdbcWriter.batchInsert(appChannelCommentMonthSummaryList);

        appChannelApplicationTreasureCommentList.clear();
        appChannelCommentSummaryList.clear();
        appChannelCommentMonthSummaryList.clear();
        ack.acknowledge();
    }


    @KafkaListener(topics = "ods_masp_channel_comment_3", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void appChannelPeaPodCommentBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<AppChannelPeaPodComment> appChannelPeaPodCommentList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentSummary> appChannelCommentSummaryList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentMonthSummary> appChannelCommentMonthSummaryList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String appInfoJson = record.value().toString();
                AppChannelPeaPodComment appChannelPeaPodComment = JSON.parseObject(appInfoJson, AppChannelPeaPodComment.class);
                appChannelPeaPodCommentList.add(appChannelPeaPodComment);

                AppChannelCommentSummary appChannelCommentSummary = new AppChannelCommentSummary();
                appChannelCommentSummary.setArmpAppId(appChannelPeaPodComment.getArmpAppId());
                appChannelCommentSummary.setTotalCommentNumber(1L);

                AppChannelCommentMonthSummary appChannelCommentMonthSummary = new AppChannelCommentMonthSummary();
                appChannelCommentMonthSummary.setArmpAppId(appChannelPeaPodComment.getArmpAppId());
                LocalDateTime localDateTime = appChannelPeaPodComment.getCommentTime();
                int year = localDateTime.getYear();
                int month = localDateTime.getMonthValue();
                appChannelCommentMonthSummary.setMonth(month);
                appChannelCommentMonthSummary.setYear(year);
                appChannelCommentMonthSummary.setTotalCommentNumber(1L);

                if(StringUtils.isNotEmpty(appChannelPeaPodComment.getRecommendType())){
                    String recommend = "推荐";
                    if (!recommend.equals(appChannelPeaPodComment.getRecommendType())) {
                        appChannelCommentSummary.setTotalBadComment(1L);
                        appChannelCommentMonthSummary.setTotalBadComment(1L);
                    } else {
                        appChannelCommentSummary.setTotalBadComment(0L);
                        appChannelCommentMonthSummary.setTotalBadComment(0L);
                    }

                }
                appChannelCommentSummaryList.add(appChannelCommentSummary);
                appChannelCommentMonthSummaryList.add(appChannelCommentMonthSummary);

                // 记录哪些app的评论发生了变化，方便做每日增量更新
                redisTemplate.opsForSet().add("appcha:app-channel-comment", appChannelPeaPodComment.getArmpAppId());
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage());
            }

        });
        dorisJdbcWriter.batchInsert(appChannelPeaPodCommentList);
        dorisJdbcWriter.batchInsert(appChannelCommentSummaryList);
        dorisJdbcWriter.batchInsert(appChannelCommentMonthSummaryList);

        appChannelPeaPodCommentList.clear();
        appChannelCommentSummaryList.clear();
        appChannelCommentMonthSummaryList.clear();
        ack.acknowledge();
    }


    @KafkaListener(topics = "ods_masp_channel_comment_2", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void appChannel360CommentBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<AppChannel360Comment> appChannel360CommentList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentSummary> appChannelCommentSummaryList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentMonthSummary> appChannelCommentMonthSummaryList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String appInfoJson = record.value().toString();
                AppChannel360Comment appChannel360Comment = JSON.parseObject(appInfoJson, AppChannel360Comment.class);
                appChannel360CommentList.add(appChannel360Comment);

                AppChannelCommentSummary appChannelCommentSummary = new AppChannelCommentSummary();
                appChannelCommentSummary.setArmpAppId(appChannel360Comment.getArmpAppId());
                appChannelCommentSummary.setTotalCommentNumber(1L);

                AppChannelCommentMonthSummary appChannelCommentMonthSummary = new AppChannelCommentMonthSummary();
                appChannelCommentMonthSummary.setArmpAppId(appChannel360Comment.getArmpAppId());
                LocalDateTime localDateTime = appChannel360Comment.getCommentTime();
                int year = localDateTime.getYear();
                int month = localDateTime.getMonthValue();
                appChannelCommentMonthSummary.setMonth(month);
                appChannelCommentMonthSummary.setYear(year);
                appChannelCommentMonthSummary.setTotalCommentNumber(1L);

                if(StringUtils.isNotEmpty(appChannel360Comment.getCommentType())){
                    String bad = "bad";
                    if (bad.equals(appChannel360Comment.getCommentType())) {
                        appChannelCommentSummary.setTotalBadComment(1L);
                        appChannelCommentMonthSummary.setTotalBadComment(1L);
                    } else {
                        appChannelCommentSummary.setTotalBadComment(0L);
                        appChannelCommentMonthSummary.setTotalBadComment(0L);
                    }

                }
                appChannelCommentSummaryList.add(appChannelCommentSummary);
                appChannelCommentMonthSummaryList.add(appChannelCommentMonthSummary);

                // 记录哪些app的评论发生了变化，方便做每日增量更新
                redisTemplate.opsForSet().add("appcha:app-channel-comment", appChannel360Comment.getArmpAppId());
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage());
            }

        });
        dorisJdbcWriter.batchInsert(appChannel360CommentList);
        dorisJdbcWriter.batchInsert(appChannelCommentSummaryList);
        dorisJdbcWriter.batchInsert(appChannelCommentMonthSummaryList);

        appChannel360CommentList.clear();
        appChannelCommentSummaryList.clear();
        appChannelCommentMonthSummaryList.clear();
        ack.acknowledge();
    }



    @KafkaListener(topics = "ods_masp_channel_comment_4", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void appChannelMilletCommentBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<AppChannelMilletComment> appChannelMilletCommentList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentSummary> appChannelCommentSummaryList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentMonthSummary> appChannelCommentMonthSummaryList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String appInfoJson = record.value().toString();
                AppChannelMilletComment appChannelMilletComment = JSON.parseObject(appInfoJson, AppChannelMilletComment.class);
                appChannelMilletCommentList.add(appChannelMilletComment);

                AppChannelCommentSummary appChannelCommentSummary = new AppChannelCommentSummary();
                appChannelCommentSummary.setArmpAppId(appChannelMilletComment.getArmpAppId());
                appChannelCommentSummary.setTotalCommentNumber(1L);

                AppChannelCommentMonthSummary appChannelCommentMonthSummary = new AppChannelCommentMonthSummary();
                appChannelCommentMonthSummary.setArmpAppId(appChannelMilletComment.getArmpAppId());
                LocalDateTime localDateTime = appChannelMilletComment.getCommentTime();
                int year = localDateTime.getYear();
                int month = localDateTime.getMonthValue();
                appChannelCommentMonthSummary.setMonth(month);
                appChannelCommentMonthSummary.setYear(year);
                appChannelCommentMonthSummary.setTotalCommentNumber(1L);

                if(StringUtils.isNotEmpty(appChannelMilletComment.getCommentScore())){
                    Pattern pattern = Pattern.compile("\\d+");
                    Matcher matcher = pattern.matcher(appChannelMilletComment.getCommentScore());
                    if (matcher.find()) {
                        String firstNumberStr = matcher.group();
                        int firstNumber = Integer.parseInt(firstNumberStr);
                        if(firstNumber <= 2){
                            appChannelCommentSummary.setTotalBadComment(1L);
                            appChannelCommentMonthSummary.setTotalBadComment(1L);
                        }else {
                            appChannelCommentSummary.setTotalBadComment(0L);
                            appChannelCommentMonthSummary.setTotalBadComment(0L);
                        }
                    }

                }
                appChannelCommentSummaryList.add(appChannelCommentSummary);
                appChannelCommentMonthSummaryList.add(appChannelCommentMonthSummary);

                // 记录哪些app的评论发生了变化，方便做每日增量更新
                redisTemplate.opsForSet().add("appcha:app-channel-comment", appChannelMilletComment.getArmpAppId());
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage());
            }

        });
        dorisJdbcWriter.batchInsert(appChannelMilletCommentList);
        dorisJdbcWriter.batchInsert(appChannelCommentSummaryList);
        dorisJdbcWriter.batchInsert(appChannelCommentMonthSummaryList);

        appChannelMilletCommentList.clear();
        appChannelCommentSummaryList.clear();
        appChannelCommentMonthSummaryList.clear();
        ack.acknowledge();
    }


    @KafkaListener(topics = "ods_masp_channel_comment_1002", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void appChannelGoogleCommentBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<AppChannelGoogleComment> appChannelGoogleCommentList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentSummary> appChannelCommentSummaryList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentMonthSummary> appChannelCommentMonthSummaryList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String appInfoJson = record.value().toString();
                AppChannelGoogleComment appChannelGoogleComment = JSON.parseObject(appInfoJson, AppChannelGoogleComment.class);
                appChannelGoogleCommentList.add(appChannelGoogleComment);

                AppChannelCommentSummary appChannelCommentSummary = new AppChannelCommentSummary();
                appChannelCommentSummary.setArmpAppId(appChannelGoogleComment.getArmpAppId());
                appChannelCommentSummary.setTotalCommentNumber(1L);

                AppChannelCommentMonthSummary appChannelCommentMonthSummary = new AppChannelCommentMonthSummary();
                appChannelCommentMonthSummary.setArmpAppId(appChannelGoogleComment.getArmpAppId());
                LocalDateTime localDateTime = appChannelGoogleComment.getCommentTime();
                int year = localDateTime.getYear();
                int month = localDateTime.getMonthValue();
                appChannelCommentMonthSummary.setMonth(month);
                appChannelCommentMonthSummary.setYear(year);
                appChannelCommentMonthSummary.setTotalCommentNumber(1L);

                if(StringUtils.isNotEmpty(appChannelGoogleComment.getCommentScore())){
                    Pattern pattern = Pattern.compile("\\d+");
                    Matcher matcher = pattern.matcher(appChannelGoogleComment.getCommentScore());
                    if (matcher.find()) {
                        String firstNumberStr = matcher.group();
                        int firstNumber = Integer.parseInt(firstNumberStr);
                        if(firstNumber <= 2){
                            appChannelCommentSummary.setTotalBadComment(1L);
                            appChannelCommentMonthSummary.setTotalBadComment(1L);
                        }else {
                            appChannelCommentSummary.setTotalBadComment(0L);
                            appChannelCommentMonthSummary.setTotalBadComment(0L);
                        }
                    }

                }
                appChannelCommentSummaryList.add(appChannelCommentSummary);
                appChannelCommentMonthSummaryList.add(appChannelCommentMonthSummary);

                // 记录哪些app的评论发生了变化，方便做每日增量更新
                redisTemplate.opsForSet().add("appcha:app-channel-comment", appChannelGoogleComment.getArmpAppId());
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage());
            }

        });
        dorisJdbcWriter.batchInsert(appChannelGoogleCommentList);
        dorisJdbcWriter.batchInsert(appChannelCommentSummaryList);
        dorisJdbcWriter.batchInsert(appChannelCommentMonthSummaryList);

        appChannelGoogleCommentList.clear();
        appChannelCommentSummaryList.clear();
        appChannelCommentMonthSummaryList.clear();
        ack.acknowledge();
    }



    @KafkaListener(topics = "ods_masp_channel_comment_26", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void appChannelMeizuCommentBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<AppChannelMeizuComment> appChannelMeizuCommentList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentSummary> appChannelCommentSummaryList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentMonthSummary> appChannelCommentMonthSummaryList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String appInfoJson = record.value().toString();
                AppChannelMeizuComment appChannelMeizuComment = JSON.parseObject(appInfoJson, AppChannelMeizuComment.class);
                appChannelMeizuCommentList.add(appChannelMeizuComment);

                AppChannelCommentSummary appChannelCommentSummary = new AppChannelCommentSummary();
                appChannelCommentSummary.setArmpAppId(appChannelMeizuComment.getArmpAppId());
                appChannelCommentSummary.setTotalCommentNumber(1L);

                AppChannelCommentMonthSummary appChannelCommentMonthSummary = new AppChannelCommentMonthSummary();
                appChannelCommentMonthSummary.setArmpAppId(appChannelMeizuComment.getArmpAppId());
                LocalDateTime localDateTime = appChannelMeizuComment.getCommentTime();
                int year = localDateTime.getYear();
                int month = localDateTime.getMonthValue();
                appChannelCommentMonthSummary.setMonth(month);
                appChannelCommentMonthSummary.setYear(year);
                appChannelCommentMonthSummary.setTotalCommentNumber(1L);

                if(StringUtils.isNotEmpty(appChannelMeizuComment.getCommentScoreStandard())){
                    Pattern pattern = Pattern.compile("\\d+");
                    Matcher matcher = pattern.matcher(appChannelMeizuComment.getCommentScoreStandard());
                    if (matcher.find()) {
                        String firstNumberStr = matcher.group();
                        int firstNumber = Integer.parseInt(firstNumberStr);
                        if(firstNumber <= 2){
                            appChannelCommentSummary.setTotalBadComment(1L);
                            appChannelCommentMonthSummary.setTotalBadComment(1L);
                        }else {
                            appChannelCommentSummary.setTotalBadComment(0L);
                            appChannelCommentMonthSummary.setTotalBadComment(0L);
                        }
                    }

                }
                appChannelCommentSummaryList.add(appChannelCommentSummary);
                appChannelCommentMonthSummaryList.add(appChannelCommentMonthSummary);

                // 记录哪些app的评论发生了变化，方便做每日增量更新
                redisTemplate.opsForSet().add("appcha:app-channel-comment", appChannelMeizuComment.getArmpAppId());
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage());
            }

        });
        dorisJdbcWriter.batchInsert(appChannelMeizuCommentList);
        dorisJdbcWriter.batchInsert(appChannelCommentSummaryList);
        dorisJdbcWriter.batchInsert(appChannelCommentMonthSummaryList);

        appChannelMeizuCommentList.clear();
        appChannelCommentSummaryList.clear();
        appChannelCommentMonthSummaryList.clear();
        ack.acknowledge();
    }


    @KafkaListener(topics = "ods_masp_channel_comment_60", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void appChannelOppoCommentBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<AppChannelOppoComment> appChannelOppoCommentList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentSummary> appChannelCommentSummaryList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentMonthSummary> appChannelCommentMonthSummaryList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String appInfoJson = record.value().toString();
                AppChannelOppoComment appChannelOppoComment = JSON.parseObject(appInfoJson, AppChannelOppoComment.class);
                appChannelOppoCommentList.add(appChannelOppoComment);

                AppChannelCommentSummary appChannelCommentSummary = new AppChannelCommentSummary();
                appChannelCommentSummary.setArmpAppId(appChannelOppoComment.getArmpAppId());
                appChannelCommentSummary.setTotalCommentNumber(1L);

                AppChannelCommentMonthSummary appChannelCommentMonthSummary = new AppChannelCommentMonthSummary();
                appChannelCommentMonthSummary.setArmpAppId(appChannelOppoComment.getArmpAppId());
                LocalDateTime localDateTime = appChannelOppoComment.getCommentTime();
                int year = localDateTime.getYear();
                int month = localDateTime.getMonthValue();
                appChannelCommentMonthSummary.setMonth(month);
                appChannelCommentMonthSummary.setYear(year);
                appChannelCommentMonthSummary.setTotalCommentNumber(1L);

                if(StringUtils.isNotEmpty(appChannelOppoComment.getCommentScore())){
                    Pattern pattern = Pattern.compile("\\d+");
                    Matcher matcher = pattern.matcher(appChannelOppoComment.getCommentScore());
                    if (matcher.find()) {
                        String firstNumberStr = matcher.group();
                        int firstNumber = Integer.parseInt(firstNumberStr);
                        if(firstNumber <= 2){
                            appChannelCommentSummary.setTotalBadComment(1L);
                            appChannelCommentMonthSummary.setTotalBadComment(1L);
                        }else {
                            appChannelCommentSummary.setTotalBadComment(0L);
                            appChannelCommentMonthSummary.setTotalBadComment(0L);
                        }
                    }

                }
                appChannelCommentSummaryList.add(appChannelCommentSummary);
                appChannelCommentMonthSummaryList.add(appChannelCommentMonthSummary);

                // 记录哪些app的评论发生了变化，方便做每日增量更新
                redisTemplate.opsForSet().add("appcha:app-channel-comment", appChannelOppoComment.getArmpAppId());
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage());
            }

        });
        dorisJdbcWriter.batchInsert(appChannelOppoCommentList);
        dorisJdbcWriter.batchInsert(appChannelCommentSummaryList);
        dorisJdbcWriter.batchInsert(appChannelCommentMonthSummaryList);

        appChannelOppoCommentList.clear();
        appChannelCommentSummaryList.clear();
        appChannelCommentMonthSummaryList.clear();
        ack.acknowledge();
    }


    @KafkaListener(topics = "ods_masp_channel_comment_422", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void appChannelAppleCommentBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<AppChannelAppleComment> appChannelAppleCommentList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentSummary> appChannelCommentSummaryList = new CopyOnWriteArrayList<>();
        List<AppChannelCommentMonthSummary> appChannelCommentMonthSummaryList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String appInfoJson = record.value().toString();
                AppChannelAppleComment appChannelAppleComment = JSON.parseObject(appInfoJson, AppChannelAppleComment.class);
                appChannelAppleCommentList.add(appChannelAppleComment);

                AppChannelCommentSummary appChannelCommentSummary = new AppChannelCommentSummary();
                appChannelCommentSummary.setArmpAppId(appChannelAppleComment.getArmpAppId());
                appChannelCommentSummary.setTotalCommentNumber(1L);

                AppChannelCommentMonthSummary appChannelCommentMonthSummary = new AppChannelCommentMonthSummary();
                appChannelCommentMonthSummary.setArmpAppId(appChannelAppleComment.getArmpAppId());
                LocalDateTime localDateTime = appChannelAppleComment.getCommentTime();
                int year = localDateTime.getYear();
                int month = localDateTime.getMonthValue();
                appChannelCommentMonthSummary.setMonth(month);
                appChannelCommentMonthSummary.setYear(year);
                appChannelCommentMonthSummary.setTotalCommentNumber(1L);

                if(StringUtils.isNotEmpty(appChannelAppleComment.getCommentScore())){
                    Pattern pattern = Pattern.compile("\\d+");
                    Matcher matcher = pattern.matcher(appChannelAppleComment.getCommentScore());
                    if (matcher.find()) {
                        String firstNumberStr = matcher.group();
                        int firstNumber = Integer.parseInt(firstNumberStr);
                        if(firstNumber <= 2){
                            appChannelCommentSummary.setTotalBadComment(1L);
                            appChannelCommentMonthSummary.setTotalBadComment(1L);
                        }else {
                            appChannelCommentSummary.setTotalBadComment(0L);
                            appChannelCommentMonthSummary.setTotalBadComment(0L);
                        }
                    }

                }
                appChannelCommentSummaryList.add(appChannelCommentSummary);
                appChannelCommentMonthSummaryList.add(appChannelCommentMonthSummary);

                // 记录哪些app的评论发生了变化，方便做每日增量更新
                redisTemplate.opsForSet().add("appcha:app-channel-comment", appChannelAppleComment.getArmpAppId());
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage());
            }

        });
        dorisJdbcWriter.batchInsert(appChannelAppleCommentList);
        dorisJdbcWriter.batchInsert(appChannelCommentSummaryList);
        dorisJdbcWriter.batchInsert(appChannelCommentMonthSummaryList);

        appChannelAppleCommentList.clear();
        appChannelCommentSummaryList.clear();
        appChannelCommentMonthSummaryList.clear();
        ack.acknowledge();
    }

    @KafkaListener(topics = "zy_masp_company_index", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void companySearchIndexBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<CompanySearchIndex> companySearchIndexList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String companySearchIndexJson = record.value().toString();
                CompanySearchIndex companySearchIndex = JSON.parseObject(companySearchIndexJson, CompanySearchIndex.class);
                companySearchIndexList.add(companySearchIndex);
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage() + record.value().toString());
                e.printStackTrace();
            }
        });
        dorisJdbcWriter.batchInsert(companySearchIndexList);
        companySearchIndexList.clear();
        ack.acknowledge();
    }

    @KafkaListener(topics = "zy_masp_company_brand_index", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void companyBrandSearchIndexBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<CompanyBrandSearchIndex> companyBrandSearchIndexList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String companyBrandSearchIndexJson = record.value().toString();
                CompanyBrandSearchIndex companyBrandSearchIndex = JSON.parseObject(companyBrandSearchIndexJson, CompanyBrandSearchIndex.class);
                companyBrandSearchIndexList.add(companyBrandSearchIndex);
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage() + record.value().toString());
                e.printStackTrace();
            }
        });
        dorisJdbcWriter.batchInsert(companyBrandSearchIndexList);
        companyBrandSearchIndexList.clear();
        ack.acknowledge();
    }


    @KafkaListener(topics = "zy_masp_company_month_index", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void companyMonthSearchIndexBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<CompanyMonthSearchIndex> companyMonthSearchIndexList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String companyMonthSearchIndexJson = record.value().toString();
                CompanyMonthSearchIndex companyMonthSearchIndex = JSON.parseObject(companyMonthSearchIndexJson, CompanyMonthSearchIndex.class);
                companyMonthSearchIndexList.add(companyMonthSearchIndex);

                if (isWithinLastSixMonths(companyMonthSearchIndex.getYear(),companyMonthSearchIndex.getMonth())){
                    addCompanyRedis(companyMonthSearchIndex.getArmpCompanyId(),"4");
                }
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage() + record.value().toString());
                e.printStackTrace();
            }
        });
        dorisJdbcWriter.batchInsert(companyMonthSearchIndexList);
        companyMonthSearchIndexList.clear();
        ack.acknowledge();
    }


    @KafkaListener(topics = "zy_masp_company_brand_month_index", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void companyBrandMonthSearchIndexBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<CompanyBrandMonthSearchIndex> companyBrandMonthSearchIndexList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String companyBrandMonthSearchIndexJson = record.value().toString();
                CompanyBrandMonthSearchIndex companyBrandMonthSearchIndex = JSON.parseObject(companyBrandMonthSearchIndexJson, CompanyBrandMonthSearchIndex.class);
                companyBrandMonthSearchIndexList.add(companyBrandMonthSearchIndex);

                if (isWithinLastSixMonths(companyBrandMonthSearchIndex.getYear(),companyBrandMonthSearchIndex.getMonth())){
                    addCompanyRedis(companyBrandMonthSearchIndex.getArmpCompanyId(),"4");
                }
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage() + record.value().toString());
                e.printStackTrace();
            }
        });
        dorisJdbcWriter.batchInsert(companyBrandMonthSearchIndexList);
        companyBrandMonthSearchIndexList.clear();
        ack.acknowledge();
    }


    @KafkaListener(topics = "zy_masp_app_index", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void appSearchIndexBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<AppSearchIndex> appSearchIndexList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String appSearchIndexJson = record.value().toString();
                AppSearchIndex appSearchIndex = JSON.parseObject(appSearchIndexJson, AppSearchIndex.class);
                appSearchIndexList.add(appSearchIndex);
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage() + record.value().toString());
                e.printStackTrace();
            }
        });
        dorisJdbcWriter.batchInsert(appSearchIndexList);
        appSearchIndexList.clear();
        ack.acknowledge();
    }

    @KafkaListener(topics = "pull_hook_interview_evaluate", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void pullHookInterviewEvaluateBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<PullHookInterviewEvaluate> pullHookInterviewEvaluateList = new CopyOnWriteArrayList<>();
        List<PullHookMonthEvaluate> pullHookMonthEvaluateList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String pullHookInterviewEvaluateJson = record.value().toString();
                PullHookInterviewEvaluate pullHookInterviewEvaluate = JSON.parseObject(pullHookInterviewEvaluateJson, PullHookInterviewEvaluate.class);
                pullHookInterviewEvaluateList.add(pullHookInterviewEvaluate);

                PullHookMonthEvaluate pullHookMonthEvaluate = new PullHookMonthEvaluate();
                BeanUtils.copyProperties(pullHookInterviewEvaluate,pullHookMonthEvaluate);
                LocalDateTime localDateTime = pullHookInterviewEvaluate.getSpiderTime();
                int year = localDateTime.getYear();
                int month = localDateTime.getMonthValue();
                pullHookMonthEvaluate.setYear(year);
                pullHookMonthEvaluate.setMonth(month);
                pullHookMonthEvaluateList.add(pullHookMonthEvaluate);


                /*if (isWithinLastSixMonths(pullHookMonthEvaluate.getYear(),pullHookMonthEvaluate.getMonth())){
                    addCompanyRedis(pullHookMonthEvaluate.getCompanyId(),"3");
                }*/

            } catch (Exception e) {
                logger.error("Exception " + e.getMessage() + record.value().toString());
                e.printStackTrace();
            }
        });
        dorisJdbcWriter.batchInsert(pullHookInterviewEvaluateList);
        dorisJdbcWriter.batchInsert(pullHookMonthEvaluateList);
        pullHookInterviewEvaluateList.clear();
        pullHookMonthEvaluateList.clear();
        ack.acknowledge();
    }

    @KafkaListener(topics = "zy_masp_app_month_index", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void appMonthSearchIndexBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<AppMonthSearchIndex> appMonthSearchIndexList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String appMonthSearchIndexJson = record.value().toString();
                AppMonthSearchIndex appMonthSearchIndex = JSON.parseObject(appMonthSearchIndexJson, AppMonthSearchIndex.class);
                appMonthSearchIndexList.add(appMonthSearchIndex);

                if (isWithinLastSixMonths(appMonthSearchIndex.getYear(),appMonthSearchIndex.getMonth())){
                    addAppRedis(appMonthSearchIndex.getArmpAppId(),"2");
                }
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage() + record.value().toString());
                e.printStackTrace();
            }
        });
        dorisJdbcWriter.batchInsert(appMonthSearchIndexList);
        appMonthSearchIndexList.clear();
        ack.acknowledge();
    }


    @KafkaListener(topics = "zy_masp_industry_index", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void industrySearchIndexBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<IndustrySearchIndex> industrySearchIndexList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String industrySearchIndexJson = record.value().toString();
                IndustrySearchIndex industrySearchIndex = JSON.parseObject(industrySearchIndexJson, IndustrySearchIndex.class);
                industrySearchIndexList.add(industrySearchIndex);
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage() + record.value().toString());
                e.printStackTrace();
            }
        });
        dorisJdbcWriter.batchInsert(industrySearchIndexList);
        industrySearchIndexList.clear();
        ack.acknowledge();
    }

    @KafkaListener(topics = "zy_masp_industry_month_index", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void industryMonthSearchIndexBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        List<IndustryMonthSearchIndex> industryMonthSearchIndexList = new CopyOnWriteArrayList<>();
        records.parallelStream().forEach(record -> {
            try {
                String industryMonthSearchIndexJson = record.value().toString();
                IndustryMonthSearchIndex industryMonthSearchIndex = JSON.parseObject(industryMonthSearchIndexJson, IndustryMonthSearchIndex.class);
                industryMonthSearchIndexList.add(industryMonthSearchIndex);
            } catch (Exception e) {
                logger.error("Exception " + e.getMessage() + record.value().toString());
                e.printStackTrace();
            }
        });
        dorisJdbcWriter.batchInsert(industryMonthSearchIndexList);
        industryMonthSearchIndexList.clear();
        ack.acknowledge();
    }


    private void addAppRedis(String appId,String type) {
        LocalDate today = LocalDate.now();
        String dateStr = today.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String value = appId+"|"+type;
        redisTemplate.opsForSet().add(RedisStrConstant.STR_APPCHA_APP_REPTILE_INCREMENT_OFFLINE_TASK+":"+dateStr, value);
    }

    private void addCompanyRedis(String companyId,String type) {
        LocalDate today = LocalDate.now();
        String dateStr = today.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String value = companyId+"|"+type;
        redisTemplate.opsForSet().add(RedisStrConstant.STR_APPCHA_COMPANY_REPTILE_INCREMENT_OFFLINE_TASK+":"+dateStr, value);
    }


    /**
     * 判断指定年月是否在当前月的前六个月，不包括当前月
     *
     * @param year  年份
     * @param month 月份 1-12
     * @return true 表示在前六个月范围内
     */
    private boolean isWithinLastSixMonths(int year, int month) {
        YearMonth target = YearMonth.of(year, month);
        YearMonth now = YearMonth.now();
        // 生成前六个月列表
        List<YearMonth> lastSixMonths = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            lastSixMonths.add(now.minusMonths(i));
        }
        return lastSixMonths.contains(target);
    }

}
