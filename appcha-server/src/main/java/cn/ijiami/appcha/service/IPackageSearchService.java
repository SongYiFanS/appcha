package cn.ijiami.appcha.service;

import cn.ijiami.appcha.entity.EsPackageInfo;
import cn.zyn.framework.es.service.IEsBaseService;

/**
 * 应用包查询
 */
public interface IPackageSearchService extends IEsBaseService<EsPackageInfo> {

    /**
     * 通过MD5查询应用包
     * @param packageMd5
     * @return
     */
    EsPackageInfo selectPackageByMd5(String packageMd5) throws Exception;

    EsPackageInfo selectPackageById(String id) throws Exception;
}
