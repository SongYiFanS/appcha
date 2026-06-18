package cn.ijiami.user.util.sms;

import cn.hutool.http.HttpUtil;
import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.user.util.JsonMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 云之讯短线工具类
 * @author wutao
 * @date 2023/3/27 10:02
 */
@Component
@Slf4j
public class YunZhiXunSmsUtil {

    /**
     * 接口请求地址
     */
    @Value("${sms.yzx.apiHost}")
    private String apiHost;

    /**
     * clientId
     */
    @Value("${sms.yzx.clientId}")
    private String clientId;

    /**
     * 密码加密后32位小写md5值
     */
    @Value("${sms.yzx.password}")
    private String password;

    /**
     * 发送变量模板短信
     * @param mobile 手机号
     * @param templateId 模板Id
     * @param param 参数
     */
    public void sendMsg(String mobile, String templateId, String param) {
        Map<String, String> paramMap = new HashMap<>(16);
        paramMap.put("clientid", clientId);
        paramMap.put("password", password);
        paramMap.put("mobile", mobile);
        paramMap.put("templateid", templateId);
        if (StringUtils.isNotBlank(param)) {
            paramMap.put("param", param);
        }
        try {
            String responseData = HttpUtil.createPost(apiHost)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json;charset=utf-8;")
                    .body(JsonMapper.toJsonString(paramMap))
                    .execute()
                    .body();
            log.debug(String.format("发送模板信息响应: [mobile=%s|templateid=%s|responseData=%s]", mobile, templateId, responseData));
            SendResponse sendResponse = (SendResponse) JsonMapper.fromJsonString(responseData, SendResponse.class);
            if(sendResponse.getCode() != 0){
                throw new AppchaCustomException("发送失败");
            }
        } catch (Exception exception) {
            log.error(String.format("发送信息时出现异常: [mobile=%s|templateid=%s]", mobile, templateId), exception);
            throw new AppchaCustomException("发送失败");
        }
    }

}
