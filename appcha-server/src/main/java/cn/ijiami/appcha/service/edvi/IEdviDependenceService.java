package cn.ijiami.appcha.service.edvi;

import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.vo.company.detail.CompanyDependenceVo;

import java.util.List;
import java.util.Map;

/**
 * edvi依赖度服务
 *
 * @author moxiaoning
 * @date 2025/2/26
 */
public interface IEdviDependenceService {

    /**
     * 获取企业服务依赖度数据集合
     *
     * @param companyDetailDto
     * @return java.util.List<cn.ijiami.common.vo.company.detail.CompanyDependenceVo>
     * @author mxn
     * @date 11:58 2025/2/27
     **/
    Map<String,Object> getDependenceInfo(CompanyDetailDto companyDetailDto) throws Exception;
}
