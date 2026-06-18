package cn.ijiami.appcha.service;

import cn.ijiami.appcha.entity.EsEnterpriseIntelligenceSpider;
import cn.ijiami.common.vo.DownsideRiskVo;
import cn.zyn.framework.es.service.IEsBaseService;

import java.util.List;

/**
 * 企业负面service
 * @author dzy
 */
public interface ICompanyDownsideService extends IEsBaseService<EsEnterpriseIntelligenceSpider> {

    /**
     * 通过appId查询企业负面消息
     * @param appId
     * @return
     * @throws Exception
     */
    List<DownsideRiskVo> findCompanyDownside(List<String> appId) throws Exception;

}
