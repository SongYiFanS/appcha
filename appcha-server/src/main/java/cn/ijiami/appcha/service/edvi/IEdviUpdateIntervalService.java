package cn.ijiami.appcha.service.edvi;

import cn.ijiami.common.dto.company.detail.CompanyDetailDto;

import java.util.Map;

/**
 * edvi更新间隔服务
 *
 * @author moxiaoning
 * @date 2025/2/26
 */
public interface IEdviUpdateIntervalService {
    /**
     * 获取更新间隔信息
     *
     * @param companyDetailDto
     * @return cn.ijiami.common.vo.company.detail.CompanyAppUpdateIntervalVo
     * @author mxn
     * @date 9:53 2025/2/27
     **/
    Map<String, Object> getUpdateIntervalInfo(CompanyDetailDto companyDetailDto) throws Exception;
}
