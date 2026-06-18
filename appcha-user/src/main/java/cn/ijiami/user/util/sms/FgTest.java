package cn.ijiami.user.util.sms;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.http.HttpUtil;
import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.user.util.JsonMapper;

import java.util.HashMap;
import java.util.Map;

public class FgTest {

    public void sendMsg(String mobile,String smsCode) {
        Map<String, String> paramMap = new HashMap<>(16);
        paramMap.put("apikey", "N13522289b7");
        paramMap.put("secret", "13522258e3a98d671");
        paramMap.put("mobile", mobile);
        paramMap.put("sign_id", "237872");
        paramMap.put("content", "您的验证码为"+smsCode+"，5分钟内有效，请勿泄露。");

        try {
            String responseData = HttpUtil.createPost("https://api.4321.sh/sms/send")
                    .header("Content-Type", "application/json;charset=utf-8;")
                    .body(JsonMapper.toJsonString(paramMap))
                    .execute()
                    .body();

            SendResponse sendResponse = (SendResponse) JsonMapper.fromJsonString(responseData, SendResponse.class);
            if(sendResponse.getCode() != 0){
                throw new AppchaCustomException("发送失败");
            }
        } catch (Exception exception) {
            throw new AppchaCustomException("发送失败");
        }
    }

    public static void main(String[] args) {
        FgTest fgTest = new FgTest();
        String smsCode = RandomUtil.randomNumbers(6);
        fgTest.sendMsg("18311348001",smsCode);
    }
}
