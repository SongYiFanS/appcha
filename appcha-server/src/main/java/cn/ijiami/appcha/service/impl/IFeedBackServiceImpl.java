package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.ApplicationAbsenceUserInput;
import cn.ijiami.appcha.entity.ApplicationCorrectErrorRecord;
import cn.ijiami.appcha.entity.CompanyAbsenceUserInput;
import cn.ijiami.appcha.entity.UserFeedback;
import cn.ijiami.appcha.mapper.ApplicationAbsenceUserInputMapper;
import cn.ijiami.appcha.mapper.ApplicationCorrectErrorRecordMapper;
import cn.ijiami.appcha.mapper.CompanyAbsenceUserInputMapper;
import cn.ijiami.appcha.mapper.UserFeedbackMapper;
import cn.ijiami.appcha.service.IFeedBackService;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.feedback.ApplicationCorrectRecordAddDto;
import cn.ijiami.common.dto.feedback.ApplicationFeedBackAddDto;
import cn.ijiami.common.dto.feedback.CompanyFeedBackAddDto;
import cn.ijiami.common.dto.feedback.UserOpinionAddDto;
import cn.ijiami.common.util.PhoneUtils;
import cn.ijiami.common.vo.feedback.ApplicationChannelVo;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.alibaba.fastjson.JSON.toJSONString;

@Service
@Slf4j
@RefreshScope
public class IFeedBackServiceImpl implements IFeedBackService {

    @Value("${feedback.channel.list:}")
    private String channelList;
    @Resource
    CompanyAbsenceUserInputMapper companyAbsenceUserInputMapper;
    @Resource
    ApplicationAbsenceUserInputMapper applicationAbsenceUserInputMapper;
    @Resource
    ApplicationCorrectErrorRecordMapper applicationCorrectErrorRecordMapper;
    @Resource
    UserFeedbackMapper userFeedbackMapper;

    @Override
    public void companyFeedBackAdd(CompanyFeedBackAddDto companyFeedBackAddDto) {
        companyFeedBackAddDto.setContactNumber(PhoneUtils.checkPhoneDecrypt(companyFeedBackAddDto.getContactNumber()));
        Long userId = UserContextHolder.getUserId();
        CompanyAbsenceUserInput companyAbsenceUserInput = new CompanyAbsenceUserInput();
        BeanUtils.copyProperties(companyFeedBackAddDto, companyAbsenceUserInput);
        companyAbsenceUserInput.setCreateTime(LocalDateTime.now());
        companyAbsenceUserInput.setUserId(userId);
        try {
            companyAbsenceUserInputMapper.insert(companyAbsenceUserInput);
        } catch (DuplicateKeyException duplicateKeyException) {
            log.info("企业反馈重复提交userId:{}--companyFeedBackAddDto:{}", userId, toJSONString(companyFeedBackAddDto));
        }catch (Exception e){
            log.error("企业反馈提交失败",e);
        }

    }

    @Override
    public List<ApplicationChannelVo> applicationChannelList(Integer channelType) {
        Gson gson = new Gson();
        Type listType = new TypeToken<List<ApplicationChannelVo>>() {}.getType();
        List<ApplicationChannelVo> applicationChannelVos=gson.fromJson(channelList, listType);
        if (Objects.isNull(channelType)){
            return applicationChannelVos;
        }
        return applicationChannelVos.stream().filter(s->s.getChannelType().equals(channelType)).collect(Collectors.toList());

    }


    @Override
    public void applicationAdd(ApplicationFeedBackAddDto applicationFeedBackAddDto) {
        applicationFeedBackAddDto.setContactNumber(PhoneUtils.checkPhoneDecrypt(applicationFeedBackAddDto.getContactNumber()));
        Long userId=UserContextHolder.getUserId();
        ApplicationAbsenceUserInput applicationAbsenceUserInput = new ApplicationAbsenceUserInput();
        BeanUtils.copyProperties(applicationFeedBackAddDto, applicationAbsenceUserInput);
        applicationAbsenceUserInput.setCreateTime(LocalDateTime.now());
        applicationAbsenceUserInput.setUserId(userId);
        try {
            applicationAbsenceUserInputMapper.insert(applicationAbsenceUserInput);
        } catch (DuplicateKeyException duplicateKeyException) {
            log.info("应用反馈重复提交userId:{}--applicationFeedBackAddDto:{}", userId, toJSONString(applicationFeedBackAddDto));
        }
    }

    @Override
    public void addApplicationCorrectRecord(ApplicationCorrectRecordAddDto applicationCorrectRecordAddDto) {
        Long userId = UserContextHolder.getUserId();
        ApplicationCorrectErrorRecord applicationCorrectErrorRecord = new ApplicationCorrectErrorRecord();
        BeanUtils.copyProperties(applicationCorrectRecordAddDto, applicationCorrectErrorRecord);
        applicationCorrectErrorRecord.setCreateTime(LocalDateTime.now());
        applicationCorrectErrorRecord.setUserId(userId);
        applicationCorrectErrorRecordMapper.insert(applicationCorrectErrorRecord);

    }

    @Override
    public void addUserOpinion(UserOpinionAddDto userOpinionAddDto) {
        userOpinionAddDto.setContactNumber(PhoneUtils.checkPhoneDecrypt(userOpinionAddDto.getContactNumber()));
        Long userId = UserContextHolder.getUserId();
        UserFeedback userFeedback = new UserFeedback();
        BeanUtils.copyProperties(userOpinionAddDto, userFeedback);
        userFeedback.setCreateTime(LocalDateTime.now());
        userFeedback.setUserId(userId);
        userFeedbackMapper.insert(userFeedback);
    }
}
