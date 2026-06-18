//package cn.ijiami.job.kafka;
//
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//
//import org.apache.kafka.clients.consumer.ConsumerRecord;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.kafka.support.Acknowledgment;
//import org.springframework.stereotype.Service;
//
//import cn.ijiami.job.service.offline.DrciService;
//import cn.zyn.framework.core.exception.ServiceException;
//
//@Service
//public class ConsumerCommentData2 {
//	
//    private static final Logger logger = LoggerFactory.getLogger(ConsumerCommentData2.class);
//    
//    @Autowired
//    private DrciService drciService;
//    
//    private final ExecutorService executorService;
//
//    public ConsumerCommentData2() {
//        this.executorService = Executors.newFixedThreadPool(4); // 创建一个固定大小的线程池
//    }
//
//    
//    @KafkaListener(topics = "appcha_DRCI_companyid", groupId = "company_detail_DRCI")
//    public void companyDetailDrci(ConsumerRecord<?, ?> record, Acknowledgment ack) {
//    	System.out.println("Received message: " + record.value());
//        executorService.submit(() -> {
//            try {
//                // 触发任务
//                processTask(record.value().toString());
//                // 提交偏移量
//                ack.acknowledge();
//            } catch (Exception e) {
//                System.err.println("Error processing message: " + record.value());
//                e.printStackTrace();
//                // 不提交偏移量，消息将被重新消费
//            }
//        });
//    }
//    
//    private void processTask(String companyId) {
//        System.out.println("Processing task: " + companyId);
//        //对企业下的app和company的DRCI字段刷新
//        try {
//			drciService.calculateAppAndCompany(companyId);
//		} catch (ServiceException e) {
//			e.printStackTrace();
//		}
//    }
//
//}
