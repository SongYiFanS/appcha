package cn.ijiami.appcha.service;

import cn.ijiami.common.vo.AppVersionVO;

/**
 * @author dzy
 */
public interface AppVersionService {

    AppVersionVO getAppVersion(String appType) throws Exception;
}
