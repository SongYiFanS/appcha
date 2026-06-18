package cn.ijiami.job.writer;

import cn.zyn.framework.core.exception.ServiceException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.document.Document;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.UpdateQuery;
import org.springframework.data.elasticsearch.core.query.UpdateResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class EsWriter {
    private static final Logger logger = LoggerFactory.getLogger(EsWriter.class);

    @Autowired
    private RestHighLevelClient restHighLevelClient;
    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;


    /**
     * 批量同步写入
     * @param dataList
     * @param index
     * @throws Exception
     */
    public <T> void write(List<T> dataList, String index) throws Exception{
        if (dataList == null) {
            logger.debug("es-Writer 数据 为空");
            logger.debug("退出es-Writer");
            return;
        }
        ObjectMapper mapper = new ObjectMapper();
        BulkRequest request = new BulkRequest();
        for(T t : dataList){
            String param = mapper.writeValueAsString(t);
            Map<String, Object> data = JSON.parseObject(param);
            data.entrySet().removeIf(object -> object.getValue() == null);

            IndexRequest indexRequest = new IndexRequest(
                    index, "_doc");
            indexRequest.id(String.valueOf(data.get("id"))).source(data);
            request.add(indexRequest);
        }
        restHighLevelClient.bulk(request, RequestOptions.DEFAULT);
    }

    /**
     * 修改
     * @param t
     * @param indexName
     * @param <T>
     */
    public <T> void modify(T t, String indexName) throws Exception{
        ObjectMapper mapper = new ObjectMapper();
        String param = mapper.writeValueAsString(t);
        Map<String, Object> map = mapper.readValue(param, Map.class);
        map.entrySet().removeIf(object -> object.getValue() == null);
        Document document = Document.create();
        document.fromJson((new JSONObject(map)).toJSONString());
        UpdateQuery updateQuery = UpdateQuery.builder(map.get("id").toString()).withDocument(document).build();
        elasticsearchRestTemplate.update(updateQuery, IndexCoordinates.of(new String[]{indexName}));
    }
}
