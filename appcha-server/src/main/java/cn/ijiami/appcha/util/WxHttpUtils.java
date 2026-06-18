package cn.ijiami.appcha.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class WxHttpUtils {

    private static final RestTemplate restTemplate = new RestTemplate();

    @Value("${mini.pay.appId:wxb4eb8f313bc4d2b8}")
    private String miniAppId;

    @Value("${mini.pay.secret:fec0a4a2539d5e5b9d0d275f1c05c67f}")
    private String miniAppSecret;

    public JSONObject getOpenId(String code){
        String url = "https://api.weixin.qq.com/sns/jscode2session"
                + "?appid=" + miniAppId
                + "&secret=" + miniAppSecret
                + "&js_code=" + code
                + "&grant_type=authorization_code";

        String result = restTemplate.getForObject(url, String.class);
        JSONObject json = JSON.parseObject(result);
        return json;
    }

    public String getAccessToken() {
        String url = "https://api.weixin.qq.com/cgi-bin/token"
                + "?grant_type=client_credential"
                + "&appid=" + miniAppId
                + "&secret=" + miniAppSecret;

        RestTemplate restTemplate = new RestTemplate();
        String result = restTemplate.getForObject(url, String.class);

        JSONObject json = JSON.parseObject(result);
        return json.getString("access_token");
    }

    public String getUserPhone(String phoneCode) {

        String accessToken = getAccessToken();

        String url = "https://api.weixin.qq.com/wxa/business/getuserphonenumber"
                + "?access_token=" + accessToken;

        JSONObject param = new JSONObject();
        param.put("code", phoneCode);

        String result = restTemplate.postForObject(url, param, String.class);

        JSONObject json = JSON.parseObject(result);
        return json.getJSONObject("phone_info").getString("phoneNumber");
    }
}
