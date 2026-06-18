package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.MessageRecord;
import cn.ijiami.appcha.mapper.MessageRecordMapper;
import cn.ijiami.appcha.service.IMessageRecordService;
import cn.ijiami.appcha.service.IUniAppPushService;
import cn.ijiami.appcha.util.HttpUtil;
import cn.ijiami.common.dto.MessageAddDTO;
import cn.ijiami.common.dto.UniAppPushDTO;
import cn.ijiami.common.enums.MessageTypeEnum;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.IUserUniAppService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
@RefreshScope
public class UniAppPushServiceImpl implements IUniAppPushService {
    @Resource
    MessageRecordMapper messageRecordMapper;
    @Resource
    HttpUtil httpUtil;
    @Resource
    IUserUniAppService iUserUniAppService;
    @Resource
    IMessageRecordService iMessageRecordService;

    @Value("${uniapp.push.url:https://env-00jy66atbwle.dev-hz.cloudbasefunction.cn/push}")
    private String pushUrl;

    @Override
    public BaseResponse<Boolean> pushMessage(UniAppPushDTO uniAppPushDTO) {
        //查询用户的cid

        //验证是否要推送
        //增加消息信息
        MessageAddDTO messageAddDTO = new MessageAddDTO();
        messageAddDTO.setUserId(uniAppPushDTO.getUserId());
        messageAddDTO.setMessageType(uniAppPushDTO.getMessageType().getValue());
        JSONObject jsonObject = new JSONObject();
        if (StringUtils.isNotBlank(uniAppPushDTO.getMessageVariable())){
            jsonObject=JSONObject.parseObject(uniAppPushDTO.getMessageVariable());
        }
        if (Objects.nonNull(uniAppPushDTO.getMessageSourceEnum())){
            jsonObject.put("source", uniAppPushDTO.getMessageSourceEnum().getCode());
        }
        if (StringUtils.isNotBlank(uniAppPushDTO.getBusinessId())){
            jsonObject.put("id", uniAppPushDTO.getBusinessId());
        }
        messageAddDTO.setRelationId(String.valueOf(uniAppPushDTO.getRelationId()));
        messageAddDTO.setMessageNote(uniAppPushDTO.getMessageNote());
        messageAddDTO.setMessageTitle(uniAppPushDTO.getMessageTitle());
        messageAddDTO.setMessageVariable(uniAppPushDTO.getMessageVariable());
        BaseResponse<MessageRecord> messageRecordBaseResponse = iMessageRecordService.addMessage(messageAddDTO);
        jsonObject.put("messageId", messageRecordBaseResponse.getData().getId());
        jsonObject.put("messageType", uniAppPushDTO.getMessageType().getValue());      //查询关联
        BaseResponse<List<String>> cidsResponse = iUserUniAppService.queryCidByUser(uniAppPushDTO.getUserId(), uniAppPushDTO.getMessageType().getValue());
        List<String> cids = cidsResponse.getData();
        if (CollectionUtils.isEmpty(cids)) {
            log.info("未找到用户cid,---msgId{}",messageRecordBaseResponse.getData().getId());
            return BaseResponse.SUCCESS(false);
        }

        //组装消息内容
        Map<String, Object> param = new HashMap<>();
        param.put("push_clientid", cids);
        param.put("title", uniAppPushDTO.getMessageType().getDescription());
        param.put("content", uniAppPushDTO.getMessageNote());
        param.put("payload", jsonObject);
        param.put("options", getOptions(uniAppPushDTO.getMessageType()));
        MessageRecord messageRecord = messageRecordBaseResponse.getData();
        messageRecord.setPushTime(System.currentTimeMillis());
        try {
            String httpJson = httpUtil.postJson(pushUrl, param);
            log.info("推送结果{}", httpJson);
            //更新消息推送时间
            messageRecord.setPushResult(httpJson);
        } catch (Exception e) {
            log.error("推送异常", e);
            messageRecord.setPushResult(e.getMessage());
        }
        messageRecordMapper.updateById(messageRecord);
        return BaseResponse.SUCCESS(true);
    }


    public JSONObject getOptions(MessageTypeEnum messageType) {
        JSONObject jsonObject = new JSONObject();
        //oppo
        JSONObject op = new JSONObject();
        JSONObject hw = new JSONObject();
        JSONObject ho = new JSONObject();
        JSONObject xm = new JSONObject();
        JSONObject vv = new JSONObject();
        op.put("/channel_id", "push_oplus_category_mild");
        hw.put("/message/android/category", "SUBSCRIPTION");
        ho.put("/android/notification/importance", "NORMAL");
        if (messageType.getCode().equals(MessageTypeEnum.SUBSCRIBE.getCode())){
            op.put("/category", "SUBSCRIPTION");
            xm.put("/extra.channel_id", "146534");
            vv.put("/category", "SUBSCRIPTION");
        }else {
            op.put("/category", "TODO");
            xm.put("/extra.channel_id", "151862");
            vv.put("/category", "TODO");
        }
        hw.put("category", "SUBSCRIPTION");
        op.put("/notify_level", "1");
        jsonObject.put("op", op);
        jsonObject.put("HO", ho);
        jsonObject.put("HW", hw);
        jsonObject.put("XM", xm);
        jsonObject.put("VV", vv);



        return jsonObject;


    }
}
