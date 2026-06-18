package cn.ijiami.appcha.service.edvi.impl;

import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.appcha.service.IAppLifeIndexService;
import cn.ijiami.appcha.service.ICompanyLifeIndexService;
import cn.ijiami.appcha.service.edvi.IEdviDependenceService;
import cn.ijiami.appcha.util.DateUtils;
import cn.ijiami.appcha.util.DoubleToBigDecimalUtil;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.enums.company.detail.AppTypeEnum;
import cn.ijiami.common.enums.company.detail.RankLevelEnum;
import cn.ijiami.common.vo.company.detail.CompanyDependenceVo;
import cn.zyn.framework.web.page.PageList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.ijiami.appcha.util.edvi.DynamicSortUtils.calculatePercentage;

/**
 * @author moxiaoning
 * @date 2025/2/26
 * @description$
 */
@Service
public class EdviDependenceServiceImpl implements IEdviDependenceService {
    @Autowired
    private ICompanyLifeIndexService companyLifeIndexService;
    @Autowired
    private IAppLifeIndexService appLifeIndexService;

    @Override
    public Map<String, Object> getDependenceInfo(CompanyDetailDto companyDetailDto) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();
        PageList<CompanyDependenceVo> pageList = new PageList<>();
        //数据清洗
        List<CompanyDependenceVo> dataList = new ArrayList<>();

        //获取自身待清晰app集合数据
        PageList<EsAppLifeIndex> selfAppInfoList = appLifeIndexService.getSelfAppSortPageList(companyDetailDto);
        List<EsAppLifeIndex> appList = selfAppInfoList.getList();
        if (appList == null || appList.size() == 0) {
            return null;
        }
        
        for (EsAppLifeIndex esAppLifeIndex : appList) {
        	String appType = String.valueOf(companyDetailDto.getAppTypeEnum().getValue());
            CompanyDependenceVo vo = new CompanyDependenceVo();
        	if(null != esAppLifeIndex.getEconomyIndustryInfo()) {
                String industrySecondId = esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();

                //行业app总数
                int total = appLifeIndexService.calculateTotal(appType, industrySecondId,"number_assets_implant_sdk_api");
                //行业均值
                BigDecimal industryAvg = appLifeIndexService.countAvgByField(appType, industrySecondId, "number_assets_implant_sdk_api");
                vo.setIndustryAvg(industryAvg);
                //行业排名
                Integer ranking = appLifeIndexService.calculateRank(appType, industrySecondId, "number_assets_implant_sdk_api", Double.valueOf(esAppLifeIndex.getNumberAssetsImplantSdkApi()),"first_publish_time",esAppLifeIndex.getFirstPublishTime());
                double percentage = calculatePercentage(ranking, total);
                vo.setIndustryRank(String.format("优于%s同类", percentage + "%"));
                //排名情况
                vo.setRankLevel(RankLevelEnum.evaluatePerformance(percentage));
                vo.setIndustryId(industrySecondId);
        	}
            vo.setAppId(esAppLifeIndex.getId());
            vo.setAssetsName(esAppLifeIndex.getName());
            vo.setAppType(AppTypeEnum.getItemByStringValue(esAppLifeIndex.getAppType()));
            vo.setDependenceCount(esAppLifeIndex.getNumberAssetsImplantSdkApi());
            vo.setSuspectedToBe(esAppLifeIndex.getSuspectedToBe());
            dataList.add(vo);
        }
        if (null == appList.get(0).getModifyTime()) {
        	resultMap.put("dataUpdateTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }else {
            resultMap.put("dataUpdateTime", appList.get(0).getModifyTime());
        }
        pageList.setList(dataList);
        pageList.setTotal(selfAppInfoList.getTotal());
        resultMap.put("dataList", pageList);
        return resultMap;
    }
}
