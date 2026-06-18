package cn.ijiami.appcha.dingding;

import cn.ijiami.appcha.config.DingTalkConfig;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiRobotSendRequest;
import com.dingtalk.api.request.OapiRobotSendRequest.Actioncard;
import com.dingtalk.api.request.OapiRobotSendRequest.Btns;
import com.dingtalk.api.request.OapiRobotSendRequest.Markdown;
import com.dingtalk.api.request.OapiRobotSendRequest.Text;
import com.taobao.api.TaobaoResponse;
import org.bouncycastle.util.encoders.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@Component
@ConditionalOnExpression("${notify.dingtalk.enable:false}")
public class DingTalkMessageSender {
    private static final Logger logger = LoggerFactory.getLogger(DingTalkMessageSender.class);
    private DingTalkConfig dingTalkConfig;

    public DingTalkMessageSender(DingTalkConfig dingTalkConfig) {
        this.dingTalkConfig = dingTalkConfig;
    }

    public boolean sendTextMessage(String msgText) {
        String logContent = msgText.replace(" ", "").replace("\n", "");

        try {
            logger.info("钉钉群机器人发送Text消息： {}", logContent);
            DingTalkClient client = new DefaultDingTalkClient(this.getUrl());
            Text text = new Text();
            text.setContent(msgText);
            OapiRobotSendRequest request = new OapiRobotSendRequest();
            request.setMsgtype(DingTalkMessageType.TEXT.getValue());
            request.setText(text);
            TaobaoResponse response = client.execute(request);
            return response.isSuccess();
        } catch (Exception var7) {
            logger.error("钉钉群机器人发送Text消息失败 : {} : {}", logContent, var7.getLocalizedMessage());
            return false;
        }
    }

    public boolean sendMarkdownMessage(String title, String msgText) {
        String logContent = msgText.replace(" ", "").replace("\n", "");

        try {
            logger.info("钉钉群机器人发送Markdown消息： {}", logContent);
            DingTalkClient client = new DefaultDingTalkClient(this.getUrl());
            Markdown markdown = new Markdown();
            markdown.setTitle(title);
            markdown.setText(msgText);
            OapiRobotSendRequest request = new OapiRobotSendRequest();
            request.setMsgtype(DingTalkMessageType.MARK_DOWN.getValue());
            request.setMarkdown(markdown);
            TaobaoResponse response = client.execute(request);
            return response.isSuccess();
        } catch (Exception var8) {
            logger.error("钉钉群机器人发送Markdown消息失败 : {} : {}", logContent, var8.getLocalizedMessage());
            return false;
        }
    }

    public boolean sendActionCardMessage(String title, String msgText) {
        String logContent = msgText.replace(" ", "").replace("\n", "");

        try {
            logger.info("钉钉群机器人发送Markdown消息： {}", logContent);
            DingTalkClient client = new DefaultDingTalkClient(this.getUrl());
            Btns btns = new Btns();
            btns.setTitle("支付响应");
            btns.setActionURL("https://www.dingtalk.com/");
            List arrayList = new ArrayList();
            arrayList.add(btns);
            Actioncard actioncard = new Actioncard();
            actioncard.setTitle(title);
            actioncard.setText(msgText);
            actioncard.setBtnOrientation("1");
            OapiRobotSendRequest request = new OapiRobotSendRequest();
            request.setMsgtype(DingTalkMessageType.ACTION_CARD.getValue());
            request.setActionCard(actioncard);
            TaobaoResponse response = client.execute(request);
            return response.isSuccess();
        } catch (Exception var10) {
            logger.error("钉钉群机器人发送ActionCard消息失败 : {} : {}", logContent, var10.getLocalizedMessage());
            return false;
        }
    }


    public boolean sendSmsCardMessage(String title, String msgText) {
        String logContent = msgText.replace(" ", "").replace("\n", "");

        try {
            logger.info("钉钉群机器人发送Markdown消息： {}", logContent);
            DingTalkClient client = new DefaultDingTalkClient(this.getSmsUrl());
            Btns btns = new Btns();
            btns.setTitle("飞鸽短信失败响应");
            btns.setActionURL("https://www.dingtalk.com/");
            List arrayList = new ArrayList();
            arrayList.add(btns);
            Actioncard actioncard = new Actioncard();
            actioncard.setTitle(title);
            actioncard.setText(msgText);
            actioncard.setBtnOrientation("1");
            OapiRobotSendRequest request = new OapiRobotSendRequest();
            request.setMsgtype(DingTalkMessageType.ACTION_CARD.getValue());
            request.setActionCard(actioncard);
            TaobaoResponse response = client.execute(request);
            return response.isSuccess();
        } catch (Exception var10) {
            logger.error("钉钉群机器人发送ActionCard消息失败 : {} : {}", logContent, var10.getLocalizedMessage());
            return false;
        }
    }


    private String getSmsUrl() throws Exception {
        String accessToken = "5709bc7b133d42483f873af254e66bed1de1637be661d9686266726def67b0bc";
        if (!this.dingTalkConfig.isEnableSignature()) {
            return String.format("https://oapi.dingtalk.com/robot/send?access_token=%s", accessToken);
        } else {
            Long timestamp = System.currentTimeMillis();
            String sign = this.getSign(timestamp, "SEC849ffeea857f7bdeea061a08d7facd9fc018381cdff0e8abf7a32da3ec780201");
            return String.format("https://oapi.dingtalk.com/robot/send?access_token=%s&timestamp=%s&sign=%s", accessToken, timestamp, sign);
        }
    }

    private String getUrl() throws Exception {
        String accessToken = this.dingTalkConfig.getAccessToken();
        if (!this.dingTalkConfig.isEnableSignature()) {
            return String.format("https://oapi.dingtalk.com/robot/send?access_token=%s", accessToken);
        } else {
            Long timestamp = System.currentTimeMillis();
            String sign = this.getSign(timestamp, this.dingTalkConfig.getSignSecret());
            return String.format("https://oapi.dingtalk.com/robot/send?access_token=%s&timestamp=%s&sign=%s", accessToken, timestamp, sign);
        }
    }

    private String getSign(Long timestamp, String secret) throws Exception {
        String stringToSign = timestamp + "\n" + secret;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes("UTF-8"), "HmacSHA256"));
        byte[] signData = mac.doFinal(stringToSign.getBytes("UTF-8"));
        return URLEncoder.encode(new String(Base64.encode(signData)), "UTF-8");
    }
}
