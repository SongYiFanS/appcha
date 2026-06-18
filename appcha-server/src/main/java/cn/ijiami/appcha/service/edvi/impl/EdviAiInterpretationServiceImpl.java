package cn.ijiami.appcha.service.edvi.impl;

import cn.ijiami.appcha.entity.EsAppInfo;
import cn.ijiami.appcha.entity.statistics.CompanyIndexRepresentativeApp;
import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.appcha.service.IAppSearchService;
import cn.ijiami.appcha.service.ICompanyLifeIndexService;
import cn.ijiami.appcha.service.edvi.IEdviAiInterpretationService;
import cn.ijiami.common.vo.CompanyRepresentAppVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * edvi AI解读服务实现
 *
 * @author system
 * @date 2026/5/13
 */
@Slf4j
@Service
public class EdviAiInterpretationServiceImpl implements IEdviAiInterpretationService {

    @Resource
    ICompanyLifeIndexService iCompanyLifeIndexService;

    @Resource
    IAppSearchService iAppSearchService;

    @Override
    public List<CompanyRepresentAppVo> getAiInterpretation(String companyInfoId, List<String> indexTypes) {
        List<CompanyRepresentAppVo> companyRepresentAppVos = new ArrayList<>();
        try {
            // 筛选该指数下的标志应用
            EsCompanyLifeIndex esCompanyLifeIndex = iCompanyLifeIndexService.querySingeCompanyLifeIndexById(companyInfoId);
            if (Objects.isNull(esCompanyLifeIndex)) {
                return companyRepresentAppVos;
            }
            List<CompanyIndexRepresentativeApp> companyIndexRepresentativeApps = esCompanyLifeIndex.getCompanyIndexRepresentativeApp();
            if (CollectionUtils.isEmpty(companyIndexRepresentativeApps)) {
                return companyRepresentAppVos;
            }

            // 过滤 indexType 在 indexTypes 中的集合
            List<CompanyIndexRepresentativeApp> filteredApps = companyIndexRepresentativeApps.stream()
                    .filter(app -> indexTypes != null && indexTypes.contains(app.getIndexType()))
                    .collect(Collectors.toList());

            if (CollectionUtils.isEmpty(filteredApps)) {
                return companyRepresentAppVos;
            }
            //将filteredApps 转为appId 为key 的map
            Map<String, CompanyIndexRepresentativeApp> companyIndexRepresentativeAppMap = filteredApps.stream()
                    .collect(Collectors.toMap(CompanyIndexRepresentativeApp::getAppId, app -> app, (existing, replacement) -> existing));

            List<String> appIds = filteredApps.stream().map(CompanyIndexRepresentativeApp::getAppId).collect(Collectors.toList());
            List<EsAppInfo> esAppInfoList = iAppSearchService.getAppInfoFlowDetailByAppIds(appIds);
            if (CollectionUtils.isEmpty(esAppInfoList)) {
                return companyRepresentAppVos;
            }
            esAppInfoList.forEach(esAppInfo -> {
                CompanyIndexRepresentativeApp companyIndexRepresentativeApp = companyIndexRepresentativeAppMap.get(esAppInfo.getId());
                if(Objects.isNull(companyIndexRepresentativeApp)){
                    return;
                }
                CompanyRepresentAppVo companyRepresentAppVo = new CompanyRepresentAppVo();
                companyRepresentAppVo.setAppName(esAppInfo.getName());
                companyRepresentAppVo.setIndexType(companyIndexRepresentativeApp.getIndexType());
                companyRepresentAppVos.add(companyRepresentAppVo);
            });

            return companyRepresentAppVos;
        } catch (Exception e) {
            log.error("获取AI解读信息失败", e);
            return companyRepresentAppVos;
        }
    }
}
