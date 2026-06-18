package cn.ijiami.job.writer;

import cn.ijiami.job.reflect.CachedClassFields;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.Base64Utils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 高级优化策略
 * 异步 Stream Load 写入
 */
@Component
@DS("doris")
public class DorisStreamLoader {

    @Autowired
    private CachedClassFields cachedClassFields;

    private final WebClient webClient = WebClient.builder()
            .baseUrl("http://172.10.4.140:8030")
            .defaultHeader("Authorization", "Basic " + Base64Utils.encodeToString("admin:pass".getBytes()))
            .build();

    public <T> Mono<String> asyncLoad(List<T> entityList, String db, String table) {
        String jsonPayload = buildJsonPayload(entityList);
        return webClient.post()
                .uri("/api/{db}/{table}/_stream_load", db, table)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(jsonPayload)
                .retrieve()
                .bodyToMono(String.class)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1)));
    }

    private <T> String buildJsonPayload(List<T> entityList){
        // 反射构建 JSON 结构
       return entityList.stream().map(
           t ->  {
               List<Field> fields = cachedClassFields.getCachedFields(t.getClass());
               JSONObject jsonObject = new JSONObject();
               for(Field field : fields){
                   String columnName = cachedClassFields.resolveColumnName(field);
                   field.setAccessible(true);
                   Object value = null;
                   try {
                       value = cachedClassFields.convertType(field.get(t));
                   }catch (Exception e){}
                   jsonObject.put(columnName, value);
               }
               return jsonObject.toJSONString();
           }
        ).collect(Collectors.joining("\n"));
    }
}
