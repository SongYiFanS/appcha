package cn.ijiami.job.kafka;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Properties;

@Component
public class KafkaProducerClient {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServer;

    private static volatile Producer<String, Object> producer;


    /**
     * 构建kafka生产者
     * @return
     */
    public Producer<String, Object> build(){
        Properties prop = new Properties();
        //此处配置的是kafka的端口
        prop.put("bootstrap.servers", bootstrapServer);
        prop.put("acks", "all");
        prop.put("retries", 0);
        prop.put("batch.size", 16384);
        prop.put("linger.ms", 1);
        prop.put("buffer.memory", 33554432);
        //配置key的序列化类
        prop.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        //配置value的序列化类
        prop.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");

        producer = new KafkaProducer<>(prop);

        return producer;
    }


    public Producer<String, Object> getProducer() {
        if (producer == null) {
            synchronized (Producer.class) {
                if (producer == null) {
                    producer = build();
                }
            }
        }
        return producer;
    }
}
