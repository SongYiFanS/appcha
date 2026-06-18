package cn.ijiami.appcha.service.edvi.impl;

import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.appcha.service.IAppLifeIndexService;
import cn.ijiami.appcha.service.ICompanyLifeIndexService;
import cn.ijiami.appcha.service.edvi.IEdviUpdateIntervalService;
import cn.ijiami.appcha.util.DateUtils;
import cn.ijiami.appcha.util.DoubleToBigDecimalUtil;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.enums.company.detail.AppTypeEnum;
import cn.ijiami.common.enums.company.detail.RankLevelEnum;
import cn.ijiami.common.vo.company.detail.CompanyAppUpdateIntervalVo;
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
public class EdviUpdateIntervalServiceImpl implements IEdviUpdateIntervalService {
    @Autowired
    private ICompanyLifeIndexService companyLifeIndexService;
    @Autowired
    private IAppLifeIndexService appLifeIndexService;

    @Override
    public Map<String, Object> getUpdateIntervalInfo(CompanyDetailDto companyDetailDto) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();
        //数据清洗
        PageList<CompanyAppUpdateIntervalVo> pageList = new PageList<>();
        List<CompanyAppUpdateIntervalVo> dataList = new ArrayList<>();

        //获取自身待清洗app集合数据
        PageList<EsAppLifeIndex> selfAppInfoList = appLifeIndexService.getSelfAppSortPageList(companyDetailDto);
        List<EsAppLifeIndex> appList = selfAppInfoList.getList();
        if (appList == null || appList.size() == 0) {
            return null;
        }

        for (EsAppLifeIndex index : appList) {
        	String appType = String.valueOf(companyDetailDto.getAppTypeEnum().getValue());
            CompanyAppUpdateIntervalVo vo = new CompanyAppUpdateIntervalVo();
        	if(null != index.getEconomyIndustryInfo()) {
                String industrySecondId = index.getEconomyIndustryInfo().getIndustrySecondId();

                //行业app总数
                int total = appLifeIndexService.calculateTotal(appType, industrySecondId, "number_assets_update_interval");

                //行业均值
                BigDecimal industryAvg = appLifeIndexService.countAvgByField(appType, industrySecondId, "number_assets_update_interval");
                vo.setIndustryAvg(industryAvg);

                //行业排名
                Integer ranking = appLifeIndexService.calculateRank(appType, industrySecondId, "number_assets_update_interval", index.getNumberAssetsUpdateInterval(),"first_publish_time",index.getFirstPublishTime());

                double percentage = calculatePercentage(ranking, total);
                vo.setIndustryRank(String.format("优于%s同类", percentage + "%"));
                //排名情况
                vo.setRankLevel(RankLevelEnum.evaluatePerformance(percentage));

                vo.setIndustryId(industrySecondId);

            }
            vo.setAppId(index.getId());
            vo.setAssetsName(index.getName());
            vo.setAppType(AppTypeEnum.getItemByStringValue(index.getAppType()));
            vo.setIntervalDays(index.getNumberAssetsUpdateInterval());
            vo.setSuspectedToBe(index.getSuspectedToBe());
            dataList.add(vo);
        }
        if (appList.get(0).getModifyTime() == null) {
            resultMap.put("dataUpdateTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        } else {
            resultMap.put("dataUpdateTime", appList.get(0).getModifyTime());
        }
        pageList.setList(dataList);
        pageList.setTotal(selfAppInfoList.getTotal());
        resultMap.put("dataList", pageList);
        return resultMap;
    }

}
