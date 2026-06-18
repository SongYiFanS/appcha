package cn.ijiami.appcha.service.edvi.impl;

import cn.ijiami.appcha.constant.StrConstant;
import cn.ijiami.appcha.entity.AppChannelEntity;
import cn.ijiami.appcha.entity.EsAppInfo;
import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.appcha.service.IAppLifeIndexService;
import cn.ijiami.appcha.service.IAppSearchService;
import cn.ijiami.appcha.service.ICompanyLifeIndexService;
import cn.ijiami.appcha.service.edvi.IEdviSurvivalRateService;
import cn.ijiami.appcha.util.CalculateUtils;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.vo.company.detail.CompanySurvivalRatePieChartAppDataVo;
import cn.ijiami.common.vo.company.detail.CompanySurvivalRatePieChartVo;
import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author moxiaoning
 * @date 2025/2/26
 * @description$
 */
@Service
public class EdviSurvivalRateServiceImpl implements IEdviSurvivalRateService {

    private static final Logger logger = LoggerFactory.getLogger(EdviSurvivalRateServiceImpl.class);

    @Autowired
    private ICompanyLifeIndexService companyLifeIndexService;
    @Autowired
    private IAppLifeIndexService appLifeIndexService;
    @Autowired
    private IAppSearchService iAppSearchService;

    @Override
    public CompanySurvivalRatePieChartVo getSurvivalRatePieChart(CompanyDetailDto companyDetailDto) throws Exception {
//        if (companyDetailDto.getIndustrySecondId() == null) {
//            return null;
//        }
        //计算结论 取同行业类型公司集合
        EsCompanyLifeIndex selfCompanyInfo = companyLifeIndexService.getSelfCompanyInfo(companyDetailDto);

        CompanySurvivalRatePieChartVo resultVo = new CompanySurvivalRatePieChartVo();
        //1.3.2版本逻辑调整：EsAppLifeIndex里只会存在在架的应用
        List<CompanySurvivalRatePieChartAppDataVo> selfAppList = new ArrayList<>();
        List<EsAppLifeIndex> onlineSelfAppList = appLifeIndexService.getSelfAppList(companyDetailDto);
        // 处理 onlineSelfAppList
        if (onlineSelfAppList != null) {
            for (EsAppLifeIndex app : onlineSelfAppList) {
                CompanySurvivalRatePieChartAppDataVo vo = new CompanySurvivalRatePieChartAppDataVo();
                vo.setAppId(app.getId());
                vo.setAppName(app.getName());
                vo.setSuspectedToBe(app.getSuspectedToBe());
                vo.setIsOffShelf(app.getIsOffShelf() != null && app.getIsOffShelf() == 1 ? "下架" : "在架");
                selfAppList.add(vo);
            }
        }
        //根据企业Id和应用类型查询下架的应用
        List<EsAppInfo> offlineSelfAppList = iAppSearchService.queryOfflineSelfAppList(companyDetailDto);
        // 处理 offlineSelfAppList
        if (offlineSelfAppList != null) {
        	//V1.5下架app相同应用名称只出现一次
        	offlineSelfAppList = offlineSelfAppList.stream()
                    .collect(Collectors.toMap(
                    		EsAppInfo::getName,   // 键：使用 name 作为去重依据
                        Function.identity(), // 值：对象本身
                        (existing, replacement) -> existing // 合并策略：保留已存在的值（第一条）
                    ))
                    .values()
                    .stream()
                    .collect(Collectors.toList());
            for (EsAppInfo app : offlineSelfAppList) {
                CompanySurvivalRatePieChartAppDataVo vo = new CompanySurvivalRatePieChartAppDataVo();
                vo.setAppId(app.getId());
                vo.setAppName(app.getName());
                vo.setIsOffShelf(app.getIsOffShelf() != null && app.getIsOffShelf() == 1 ? "下架" : "在架");
                List<AppChannelEntity> appChannelEntityList = app.getChannelList();
                if (!org.springframework.util.CollectionUtils.isEmpty(appChannelEntityList)) {
                    List<String> channelIdList = app.getChannelList()
                            .stream()
                            .map(AppChannelEntity::getChannelId)
                            .collect(Collectors.toList());
                    if ("1".equals(app.getAppType())){
                        vo.setSuspectedToBe(CalculateUtils.containsAny(channelIdList, StrConstant.AUTH_CHANNEL_ID_LIST));
                    }else if ("2".equals(app.getAppType())){
                        vo.setSuspectedToBe(CalculateUtils.containsAny(channelIdList, Collections.singletonList("422")));
                    }
                }else {
                    vo.setSuspectedToBe(true);
                }
                selfAppList.add(vo);
            }
        }



        if (selfCompanyInfo == null || CollectionUtils.isEmpty(selfAppList)) {
//            throw new IjiamiApplicationException("查询不到指定企业关联信息");
            return null;
        }
        //应用列表数据
        /*Map<String, String> dataMap = selfAppList.stream()
                .filter(app -> app.getName() != null)
                .collect(Collectors.toMap(
                        EsAppInfo::getName,
                        app -> app.getIsOffShelf() == 2 ? "在架" : "下架",
                        (oldVal, newVal) -> newVal
                ));*/

        resultVo.setAppData(selfAppList);

        // 统计基数（包含空集合处理）
        long total = selfAppList.size();
        if (total == 0) {
            return null;
        }

        // 状态统计（防御空值）
        long onlineCount = selfAppList.stream()
                .filter(app -> app.getIsOffShelf() != null)
                .filter(app -> "在架".equals(app.getIsOffShelf()))
                .count();

        long offlineCount = selfAppList.stream()
                .filter(app -> app.getIsOffShelf() != null)
                .filter(app -> "下架".equals(app.getIsOffShelf()))
                .count();

        // 百分比计算（处理除零异常）
        double onlinePercent = total > 0 ?
                (onlineCount * 100.0) / total : 0.0;
        double offlinePercent = total > 0 ?
                (offlineCount * 100.0) / total : 0.0;

        resultVo.setOnLineRate(onlinePercent);
        resultVo.setOffLineRate(offlinePercent);
        
        //v1.1.1需求优化：数字资产存活率-企业指数在行业中的排名（前端处理，这里废弃）
//        String industrySecondName = "--";
//        Integer survivalRateRanking;
//        double survivalPercentage = 0.0;
//        List<NumberAssetsCompanyIndustryRanking> numberAssetsCompanyIndustryRankingList = selfCompanyInfo.getNumberAssetsCompanyIndustryRankingList();
//        for (NumberAssetsCompanyIndustryRanking info : numberAssetsCompanyIndustryRankingList) {
//            if (info.getIndustryId().equals(companyDetailDto.getIndustrySecondId())) {
//                survivalPercentage = info.getNumberAssetsSurvivalRate();
//                industrySecondName = info.getIndustryName();
//                break;
//            }
//        }
//        survivalRateRanking = companyLifeIndexService.calculateRankByAppIndustry(companyDetailDto.getIndustrySecondId(), "number_assets_survival_rate", survivalPercentage);
//        logger.info("survivalRateRanking:{}", survivalRateRanking);
//        int companyTotal = companyLifeIndexService.calculateTotalByAppIndustry(companyDetailDto.getIndustrySecondId(), "number_assets_survival_rate");
//        logger.info("companyTotal:{}", companyTotal);
//        survivalPercentage = calculatePercentage(survivalRateRanking, companyTotal);
//        logger.info("survivalPercentage:{}", survivalPercentage);
//        //名次
//        resultVo.setRankValue(survivalPercentage);
//        resultVo.setRankLevel(RankLevelEnum.evaluatePerformance(survivalPercentage));
//        resultVo.setIndustryRank(String.format("企业数字资产存活率在%s行业中排名优于%s企业，排名情况%s", industrySecondName, survivalPercentage + "%", resultVo.getRankLevel().getName()));

        //设置更新时间
        resultVo.setDataUpdateTime(selfCompanyInfo.getModifyTime());

        return resultVo;
    }
}
