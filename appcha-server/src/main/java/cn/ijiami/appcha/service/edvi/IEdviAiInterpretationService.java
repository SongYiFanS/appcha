package cn.ijiami.appcha.service.edvi;

import cn.ijiami.common.vo.CompanyRepresentAppVo;

import java.util.List;

/**
 * edvi AI解读服务
 *
 * @author system
 * @date 2026/5/13
 */
public interface IEdviAiInterpretationService {

    /**
     * 获取AI解读信息
     *
     * @param companyDetailDto 企业详情DTO
     * @return cn.ijiami.common.vo.company.detail.AiInterpretationResultVo
     * @author system
     * @date 2026/5/13
     **/
    List<CompanyRepresentAppVo> getAiInterpretation(String companyInfoId,  List<String> indexTypes);

}
