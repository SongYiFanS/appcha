package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.MessageRecord;
import cn.ijiami.appcha.entity.UserMessageQuantity;
import cn.ijiami.appcha.mapper.MessageRecordMapper;
import cn.ijiami.appcha.mapper.UserAppFollowMapper;
import cn.ijiami.appcha.mapper.UserCompanyFollowMapper;
import cn.ijiami.appcha.mapper.UserMessageQuantityMapper;
import cn.ijiami.appcha.service.IMessageRecordService;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.MessageAddDTO;
import cn.ijiami.common.dto.MessagePageDTO;
import cn.ijiami.common.dto.MessagePageMapperDTO;
import cn.ijiami.common.dto.MessageReadDTO;
import cn.ijiami.common.vo.MessagePageVo;
import cn.ijiami.common.vo.UserMessageTotalVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.zyn.framework.web.domain.PageListResult;
import cn.zyn.framework.web.domain.PageTable;
import cn.zyn.framework.web.page.PageList;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * <p>
 * 消息记录 服务实现类
 * </p>
 *
 * @author hj
 * @since 2026-05-08
 */

@Slf4j
@Service
@RefreshScope
public class MessageRecordServiceImpl implements IMessageRecordService {
    @Resource
    MessageRecordMapper messageRecordMapper;
    @Resource
    UserCompanyFollowMapper userCompanyFollowMapper;
    @Resource
    UserAppFollowMapper userAppFollowMapper;
    @Resource
    UserMessageQuantityMapper userMessageQuantityMapper;
    @Value("${messageCenter.condition.list:}")
    private String conditionList;

    @Override
    public BaseResponse<UserMessageTotalVo> unreadTotal() {
        Long userId = UserContextHolder.getUserId();
        if (Objects.isNull(userId)) {
            return BaseResponse.OK();
        }
        UserMessageTotalVo userMessageTotalVo = new UserMessageTotalVo();
        //查询未读消息数量
        QueryWrapper<UserMessageQuantity> userMessageQuantityQueryWrapper = new QueryWrapper<>();
        userMessageQuantityQueryWrapper.eq("user_id", userId);
        UserMessageQuantity userMessageQuantity = userMessageQuantityMapper.selectOne(userMessageQuantityQueryWrapper);
        userMessageTotalVo.setMessageTotal(Objects.isNull(userMessageQuantity)?0L:userMessageQuantity.getUnreadTotal());
        userMessageTotalVo.setFocusTotal(userCompanyFollowMapper.unreadAllTotal(userId));
        return BaseResponse.SUCCESS(userMessageTotalVo);
    }

    @Override
    @Transactional
    public BaseResponse<Long> read(MessageReadDTO messageReadDTO) {
        Long userId = UserContextHolder.getUserId();
        QueryWrapper<UserMessageQuantity> userMessageQuantityQueryWrapper = new QueryWrapper<>();
        userMessageQuantityQueryWrapper.eq("user_id", userId);
        UserMessageQuantity userMessageQuantity = userMessageQuantityMapper.selectOne(userMessageQuantityQueryWrapper);
        //查询该消息是否阅读
        QueryWrapper<MessageRecord> messageRecordQueryWrapper=new QueryWrapper<>();
        messageRecordQueryWrapper.eq("id",messageReadDTO.getMessageId());
        messageRecordQueryWrapper.eq("read_status",0);
        MessageRecord messageRecord = messageRecordMapper.selectOne(messageRecordQueryWrapper);
        if (Objects.isNull(messageRecord)) {
            return BaseResponse.SUCCESS(Objects.isNull(userMessageQuantity)?0L:userMessageQuantity.getUnreadTotal());
        }
        //更新状态 修改统计数据
        messageRecord.setReadStatus(1);
        messageRecord.setReadTime(System.currentTimeMillis());
        messageRecordMapper.updateById(messageRecord);
        userMessageQuantityMapper.reduceUnChangeNum(messageRecord.getUserId(), 1);
        return BaseResponse.SUCCESS(Objects.isNull(userMessageQuantity)?0L:userMessageQuantity.getUnreadTotal()-1);
    }

    @Override
    public BaseResponse<JSONArray> conditionList() {
        if (StringUtils.isBlank(conditionList)) {
            return BaseResponse.OK();
        }
        return BaseResponse.SUCCESS(JSONArray.parseArray(conditionList));
    }

    @Override
    public PageListResult<MessagePageVo> pageList(MessagePageDTO messagePageDTO) {
        Long userId = UserContextHolder.getUserId();
        if (Objects.isNull(userId)) {
            return null;
        }
        Page<MessagePageVo> page = new Page<>(messagePageDTO.getPage(), messagePageDTO.getRows());
        PageListResult<MessagePageVo> commonPageInfo = new PageListResult<>();
        MessagePageMapperDTO messagePageMapperDTO = buildMessagePageMapperDTO(messagePageDTO);
        IPage<MessagePageVo> messagePageVoIPage = messageRecordMapper.queryMessagePageVoPage(page, messagePageMapperDTO, userId);
        PageList<MessagePageVo> messagePageVoPageList = new PageList<>();
        PageTable<MessagePageVo> messagePageVoPageTable = new PageTable<>();
        messagePageVoPageList.setPageNum((int) messagePageVoIPage.getCurrent());
        messagePageVoPageList.setPageSize((int) messagePageVoIPage.getSize());
        messagePageVoPageList.setTotal((int) messagePageVoIPage.getTotal());
        messagePageVoPageList.setTotalPage((int) messagePageVoIPage.getPages());
        messagePageVoPageList.setList(messagePageVoIPage.getRecords());
        messagePageVoPageTable.setTotalCount(messagePageVoIPage.getTotal());
        messagePageVoPageTable.setPageData(messagePageVoPageList);
        messagePageVoPageTable.setPageData(messagePageVoPageList);
        commonPageInfo.setData(messagePageVoPageTable);
        return commonPageInfo;
    }

    @Override
    @Transactional
    public BaseResponse<MessageRecord> addMessage(MessageAddDTO messageAddDTO) {
        //写入数据
        MessageRecord messageRecord=new MessageRecord();
        BeanUtils.copyProperties(messageAddDTO,messageRecord);
        messageRecord.setCreateTime(LocalDateTime.now());
        messageRecordMapper.insert(messageRecord);
        //查询该用户是否有信息
        QueryWrapper<UserMessageQuantity> userMessageQuantityQueryWrapper = new QueryWrapper<>();
        userMessageQuantityQueryWrapper.eq("user_id", messageAddDTO.getUserId());
        UserMessageQuantity userMessageQuantity = userMessageQuantityMapper.selectOne(userMessageQuantityQueryWrapper);
        if (Objects.isNull(userMessageQuantity)) {
            //新增数据
            userMessageQuantity = new UserMessageQuantity();
            userMessageQuantity.setUserId(messageAddDTO.getUserId());
            userMessageQuantity.setCreateTime(LocalDateTime.now());
            try {
                userMessageQuantityMapper.insert(userMessageQuantity);
            } catch (DuplicateKeyException e) {
                log.error("用户消息统计写入重复,userId--{}",messageAddDTO.getUserId());
            }
        }
        //增加未读数量
        userMessageQuantityMapper.addChangeNum(messageAddDTO.getUserId());
        return BaseResponse.SUCCESS(messageRecord);
    }

    public MessagePageMapperDTO buildMessagePageMapperDTO(MessagePageDTO messagePageDTO) {
        MessagePageMapperDTO messagePageMapperDTO = new MessagePageMapperDTO();
        if (messagePageDTO.getMessageType() != 0) {
            messagePageMapperDTO.setMessageType(messagePageDTO.getMessageType());
        }
        if (messagePageDTO.getDateScope() != -1) {
            messagePageMapperDTO.setEndDate(LocalDateTime.now());
            messagePageMapperDTO.setBeginDate(LocalDateTime.now().plusDays(-messagePageDTO.getDateScope()).toLocalDate().atStartOfDay());

        }
        return messagePageMapperDTO;
    }
}
