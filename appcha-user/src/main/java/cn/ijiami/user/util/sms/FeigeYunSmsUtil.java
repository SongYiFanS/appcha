package cn.ijiami.user.util.sms;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.http.HttpUtil;
import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.user.data.MessageInfo;
import cn.ijiami.user.util.JsonMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 飞鸽云短信工具类
 */
@Slf4j
@Component
public class FeigeYunSmsUtil {

    /**
     * url
     */
    @Value("${sms.fgy.url:https://api.4321.sh/sms/send}")
    private String url;

    /**
     * apikey
     */
    @Value("${sms.fgy.apikey:N1395913243}")
    private String apikey;

    /**
     * secret
     */
    @Value("${sms.fgy.secret:1395912b07f87ba67}")
    private String secret;

    /**
     * 签名id
     */
    @Value("${sms.fgy.signId:253363}")
    private String appchaSignId;

    @Value("${sms.fgy.companySignId:253359}")
    private String companySignId;

    public void sendMsg(String mobile, String smsCode,String signType) {
        Map<String, String> paramMap = new HashMap<>(16);
        paramMap.put("apikey", apikey);
        paramMap.put("secret", secret);
        paramMap.put("mobile", mobile);
        if(StringUtils.isEmpty(signType)){
            paramMap.put("sign_id", appchaSignId);
        }else {
            paramMap.put("sign_id", companySignId);
        }

        paramMap.put("content", "您的验证码为" + smsCode + "，5分钟内有效，请勿泄露。");

        try {
            String responseData = HttpUtil.createPost(url)
                    .header("Content-Type", "application/json;charset=utf-8;")
                    .body(JsonMapper.toJsonString(paramMap))
                    .execute()
                    .body();
            SendResponse sendResponse = (SendResponse) JsonMapper.fromJsonString(responseData, SendResponse.class);
            if (sendResponse.getCode() != 0) {
                throw new AppchaCustomException("发送失败");
            }
        } catch (Exception exception) {
            throw new AppchaCustomException("发送失败");
        }
    }

    public void sendAiReportMsg(String mobile, String content, Integer templateId) {
        Map<String, Object> paramMap = new HashMap<>(16);
        paramMap.put("apikey", apikey);
        paramMap.put("secret", secret);
        paramMap.put("mobile", mobile);
        paramMap.put("sign_id", companySignId);
        paramMap.put("template_id", templateId);
        paramMap.put("content", content);
        try {
            String responseData = HttpUtil.createPost("https://api.4321.sh/sms/template")
                    .header("Content-Type", "application/json;charset=utf-8;")
                    .body(JsonMapper.toJsonString(paramMap))
                    .execute()
                    .body();
            log.info("飞鸽短信发送的电话为 {} 内容为 {}", mobile, content);
            SendResponse sendResponse = (SendResponse) JsonMapper.fromJsonString(responseData, SendResponse.class);
            if (sendResponse.getCode() != 0) {
                log.error("发送失败: {}", sendResponse.getMsg());
                throw new AppchaCustomException("发送失败");
            }
        } catch (Exception exception) {
            throw new AppchaCustomException("发送失败");
        }
    }

    public static void main(String[] args) {
        FeigeYunSmsUtil feigeYunSmsUtil = new FeigeYunSmsUtil();
        String smsCode = RandomUtil.randomNumbers(6);
        feigeYunSmsUtil.sendMsg("18311348001", smsCode,null);
    }
}
