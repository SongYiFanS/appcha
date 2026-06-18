package cn.ijiami.appcha.service;

import cn.ijiami.appcha.entity.EsPoliceReportSpider;
import cn.ijiami.common.vo.DownsideRiskVo;
import cn.zyn.framework.es.service.IEsBaseService;

import java.util.List;

/**
 * 警情负面service
 * @author dzy
 */
public interface IPoliceDownsideService extends IEsBaseService<EsPoliceReportSpider> {

    /**
     * 通过appId查询警情负面消息
     * @param appId
     * @return
     * @throws Exception
     */
    List<DownsideRiskVo> findPoliceDownside(List<String> appId) throws Exception;
}
