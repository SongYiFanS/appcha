package cn.ijiami.appcha.service;

import cn.ijiami.common.dto.feedback.ApplicationCorrectRecordAddDto;
import cn.ijiami.common.dto.feedback.ApplicationFeedBackAddDto;
import cn.ijiami.common.dto.feedback.CompanyFeedBackAddDto;
import cn.ijiami.common.dto.feedback.UserOpinionAddDto;
import cn.ijiami.common.vo.feedback.ApplicationChannelVo;

import java.util.List;

public interface IFeedBackService {

    //企业搜索不存在反馈
    void companyFeedBackAdd(CompanyFeedBackAddDto companyFeedBackAddDto) throws RuntimeException;

    //应用反馈不存在可选择渠道
    List<ApplicationChannelVo> applicationChannelList(Integer channelType);

    //应用搜索不存在反馈
    void applicationAdd(ApplicationFeedBackAddDto applicationFeedBackAddDto);

    //应用纠错提交
    void addApplicationCorrectRecord(ApplicationCorrectRecordAddDto applicationCorrectRecordAddDto);

    //用户意见反馈
    void addUserOpinion(UserOpinionAddDto userOpinionAddDto);

}
