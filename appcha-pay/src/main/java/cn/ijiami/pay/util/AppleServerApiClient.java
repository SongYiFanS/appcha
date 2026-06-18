package cn.ijiami.pay.util;

import cn.ijiami.pay.config.AppleConfig;
import com.alibaba.fastjson.JSONObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

public class AppleServerApiClient {

    private final AppleConfig config;
    private final RestTemplate restTemplate = new RestTemplate();

    public AppleServerApiClient(AppleConfig config) {
        this.config = config;
    }

    /**
     * 根据 transactionId 查询交易（订阅必用）
     */
    public JSONObject getTransaction(String transactionId) {
        String jwt = AppleJwtUtil.generateToken(config);

        String url = config.isSandbox()
                ? "https://api.storekit-sandbox.itunes.apple.com/inApps/v1/transactions/" + transactionId
                : "https://api.storekit.itunes.apple.com/inApps/v1/transactions/" + transactionId;

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(jwt);

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<String> response =
                restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        return JSONObject.parseObject(response.getBody());
    }
}
