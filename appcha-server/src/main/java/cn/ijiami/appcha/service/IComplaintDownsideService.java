package cn.ijiami.appcha.service;

import cn.ijiami.appcha.entity.EsComplaintInfoSpider;
import cn.ijiami.common.vo.DownsideRiskVo;
import cn.zyn.framework.es.service.IEsBaseService;

import java.util.List;

/**
 * 投诉负面service
 * @author dzy
 */
public interface IComplaintDownsideService extends IEsBaseService<EsComplaintInfoSpider> {

    /**
     * 通过appId查询投诉负面消息
     * @param appId
     * @return
     * @throws Exception
     */
    List<DownsideRiskVo> findComplaintDownside(List<String> appId) throws Exception;

}
