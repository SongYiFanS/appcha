package cn.ijiami.user.service.impl;

import cn.hutool.core.convert.Convert;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.MessageDto;
import cn.ijiami.common.dto.MessageQueryDto;
import cn.ijiami.common.dto.MessageUpdateStatusDto;
import cn.ijiami.common.enums.EmailActivationStatusEnum;
import cn.ijiami.common.enums.EmailCallStatusEnum;
import cn.ijiami.common.vo.MessageVo;
import cn.ijiami.framework.common.exception.IjiamiApplicationException;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.framework.email.IEmailService;
import cn.ijiami.framework.email.SimpleEmail;
import cn.ijiami.framework.redis.service.RedisService;
import cn.ijiami.user.entity.Message;
import cn.ijiami.user.entity.UserAccountInfo;
import cn.ijiami.user.mapper.MessageMapper;
import cn.ijiami.user.mapper.UserAccountInfoMapper;
import cn.ijiami.user.service.IMessageService;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 账户信息service实现类
 *
 * @author penghairong
 * @data 2023-03-23
 */

@Slf4j
@Service
public class MessageServiceImpl implements IMessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private RedisService redisService;

    @Autowired
    private UserAccountInfoMapper userAccountInfoMapper;

    @Autowired
    private IEmailService iEmailService;

    @Value("${spring.mail.username}")
    private String fromMailName;

    /**
     * 查询消息详情
     *
     * @param messageDto
     * @return BaseResponse<MessageVo>
     */
    @Override
    public BaseResponse<MessageVo> findMessageDetail(MessageDto messageDto) {
        //查询用户基本信息
        LambdaQueryWrapper<Message> wrapper = Wrappers.lambdaQuery(Message.class)
                .like(Message::getTitle, messageDto.getTitle());
        Message message = messageMapper.selectOne(wrapper);
        MessageVo vo = new MessageVo();
        BeanUtils.copyProperties(message, vo);
        return BaseResponse.SUCCESS(vo);
    }

    /**
     * 保存
     *
     * @param messageDto
     * @return BaseResponse<Integer>
     */
    @Override
    public BaseResponse<Integer> save(MessageDto messageDto) {
        //转换对象
        Message message = new Message();
        BeanUtils.copyProperties(messageDto, message);
        //设置消息为未读状态
        message.setStatus(2);
        message.setCreatedBy(messageDto.getReceiver());
        message.setCreatedTime(LocalDateTime.now());
        int count = messageMapper.insert(message);
        if (count != 0) {
            //设置消息为未读状态
            Boolean statusSave = redisService.set(messageDto.getReceiver().toString() + message.getId(), 2);
            if (!statusSave) {
                log.info("redis消息设置失败");
            }
            //先判断用户是否绑定邮箱
            //查询用户基本信息
            LambdaQueryWrapper<UserAccountInfo> wrapper = Wrappers.lambdaQuery(UserAccountInfo.class)
                    .eq(UserAccountInfo::getUserId, messageDto.getReceiver());
            UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(wrapper);
            if (userAccountInfo != null && StringUtils.isNotEmpty(userAccountInfo.getEmail())
                    && userAccountInfo.getIsEmailActivation() == EmailActivationStatusEnum.YES
                    && userAccountInfo.getIsEmailCall() == EmailCallStatusEnum.OPEN) {
                //发送邮件
                SimpleEmail simpleEmail = new SimpleEmail();
                simpleEmail.setFromAddr(fromMailName);
                simpleEmail.setToAddr(userAccountInfo.getEmail());
                simpleEmail.setSubject(message.getTitle());
                simpleEmail.setContent(message.getContent());
                try {
                    iEmailService.sendEmail(simpleEmail);
                } catch (IjiamiApplicationException e) {
                    log.info("发送邮件失败：" + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                log.info("用户未绑定邮箱!");
            }
        }
        return BaseResponse.SUCCESS(count);
    }

    /**
     * 更新消息状态
     *
     * @param messageDto
     * @return BaseResponse<Integer>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Integer> updateStatus(MessageUpdateStatusDto messageDto) {
        //转换对象
        Message message = new Message();
        BeanUtils.copyProperties(messageDto, message);
        message.setStatus(messageDto.getStatus());
        int status = messageMapper.updateById(message);
        //更新redis消息记录状态
        if (status != 0 && messageDto.getStatus() == 1) {
            Boolean redisUpdate = redisService.set(UserContextHolder.getUserId().toString() + message.getId(), messageDto.getStatus());
            if (!redisUpdate) {
                log.info("redis消息状态更新失败!");
            }
        }
        return BaseResponse.SUCCESS(status);
    }

    /**
     * 批量更新消息状态
     *
     * @param messageDtoList
     * @return BaseResponse<Integer>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Integer> updateBatchStatus(List<MessageUpdateStatusDto> messageDtoList) {
        if (messageDtoList == null || messageDtoList.isEmpty()) {
            BaseResponse.FAIL("未选择消息");
        }
        AtomicInteger status = new AtomicInteger();
        messageDtoList.forEach(messageDto -> {
            updateStatus(messageDto);
        });
        return BaseResponse.SUCCESS(status.get());
    }

    /**
     * 更新消息信息为全部已读状态
     *
     * @return seResponse<Boolean>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Boolean> updateAllStatusRead() {
        List<Message> messageList = messageMapper.selectList(new QueryWrapper<Message>().lambda()
                .eq(UserContextHolder.getUserId() != null, Message::getReceiver, UserContextHolder.getUserId())
                .eq(Message::getStatus, 2)
                .orderByDesc(Message::getCreatedTime));
        messageList.forEach(message -> {
            //转换对象
            MessageUpdateStatusDto messageUpdateStatusDto = new MessageUpdateStatusDto();
            messageUpdateStatusDto.setId(message.getId());
            messageUpdateStatusDto.setStatus(1);
            updateStatus(messageUpdateStatusDto);
        });
        return BaseResponse.SUCCESS(true);
    }

    /**
     * 查询列表
     *
     * @param messageDto
     * @return BaseResponse<CommonPageInfo < MessageVo>>
     */
    @Override
    public BaseResponse<CommonPageInfo<MessageVo>> queryListPage(MessageQueryDto messageDto) {
        if (messageDto.getPage() != 0 && messageDto.getRows() != 0) {
            PageHelper.startPage(Long.valueOf(messageDto.getPage()).intValue(), Long.valueOf(messageDto.getRows()).intValue());
        }
        LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserContextHolder.getUserId() != null, Message::getReceiver, UserContextHolder.getUserId());
        queryWrapper.like(messageDto.getTitle() != null, Message::getTitle, messageDto.getTitle());
        queryWrapper.like(messageDto.getContent() != null, Message::getContent, messageDto.getContent());
        if (messageDto.getStatus() != null) {
            queryWrapper.eq(Message::getStatus, messageDto.getStatus());
        } else {
            queryWrapper.in(Message::getStatus, 1, 2);
        }
        queryWrapper.orderByDesc(Message::getCreatedTime);
        List<Message> messageList = messageMapper.selectList(queryWrapper);
        PageInfo<Message> pageInfo = new PageInfo<>(messageList);
        CommonPageInfo<MessageVo> commonPageInfo = Convert.convert(CommonPageInfo.class, pageInfo);
        List<MessageVo> messageListVo = new ArrayList<>();
        //查询redis中消息的状态，并设置
        messageList.forEach(message -> {
            Object limitObj = redisService.get(UserContextHolder.getUserId().toString() + message.getId());
            if (limitObj != null) {
                int statusRedis = (int) limitObj;
                message.setStatus(statusRedis);
            }
            //转换对象
            MessageVo messageVo = new MessageVo();
            BeanUtils.copyProperties(message, messageVo);
            messageListVo.add(messageVo);
        });
        commonPageInfo.setList(messageListVo);
        return BaseResponse.SUCCESS(commonPageInfo);
    }

    /**
     * 查询消息总条数
     *
     * @return BaseResponse<Long>
     */
    @Override
    public BaseResponse<Long> selectCount() {
        LambdaQueryWrapper<Message> wrapper = new QueryWrapper<Message>().lambda()
                .eq(Message::getReceiver, UserContextHolder.getUserId())
                .eq(Message::getStatus, 2);
        return BaseResponse.SUCCESS(messageMapper.selectCount(wrapper));
    }

    @Override
    public void fgShortMessageNotify(JSONObject data) {
        JSONArray jsonArray = data.getJSONArray("data");
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            String status = jsonObject.getString("status");
            if (status.equals("DELIVRD")) {
                continue;
            }

            // 说明发送失败了
            String mobile = jsonObject.getString("mobile");
            // 在redis中获取缓存
            log.warn("发送失败手机信息: {}", jsonObject.toString());
            Object msg = redisService.get(mobile);
            JSONObject msgJson = JSONObject.parseObject(msg.toString());

        }
    }

}
