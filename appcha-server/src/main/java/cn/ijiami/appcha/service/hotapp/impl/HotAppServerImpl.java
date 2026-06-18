package cn.ijiami.appcha.service.hotapp.impl;

import cn.ijiami.appcha.entity.AppletStatistics;
import cn.ijiami.appcha.entity.EsAppInfo;
import cn.ijiami.appcha.mapper.AppletStatisticsMapper;
import cn.ijiami.appcha.mapper.doris.AppChannelCommentSummaryMapper;
import cn.ijiami.appcha.mapper.doris.AppChannelOnlyCommentMapper;
import cn.ijiami.appcha.service.hotapp.HotAppServer;
import cn.ijiami.appcha.util.DateUtils;
import cn.ijiami.common.dto.hotapp.HotAppDetailDto;
import cn.ijiami.common.dto.hotapp.HotAppDto;
import cn.ijiami.common.enums.IndustryTypeEnum;
import cn.ijiami.common.search.CompanyEntityInfo;
import cn.ijiami.common.vo.CategoryTypeVo;
import cn.ijiami.common.vo.hotapp.HotAppVo;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author syf
 * @date 2026-2-25 11:56
 */

@Slf4j
@Service
public class HotAppServerImpl implements HotAppServer {


    @Autowired
    private AppletStatisticsMapper appletStatisticsMapper;

    @Autowired
    private AppChannelCommentSummaryMapper appChannelCommentSummaryMapper;

    @Autowired
    private AppChannelOnlyCommentMapper appChannelOnlyCommentMapper;

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    private final List<String> channelList = new ArrayList<String>(){{
        add("36");//华为应用市场
        add("65");//vivo
        add("60");//oppo
        add("26");//魅族
        add("1");//应用宝
        add("422");//App Store
        add("2");//360手机助手
        add("3");//豌豆荚
        add("4");//小米应用商店
        add("14");//百度手机助手
    }};

    private final List<Integer> orderList = new ArrayList<Integer>(){{
        add(10);//视频
        add(3);//教育
        add(4);//旅游
        add(6);//电商
        add(7);//游戏
        add(2);//银行
        add(5);//基金
        add(1);//医疗
        add(9);//运动
        add(8);//资讯
        add(11);//政务
    }};

    @Override
    public Map<Integer,List<HotAppVo>> list(HotAppDto hotAppDto) {
        QueryWrapper<AppletStatistics> queryWrapper = new QueryWrapper<>();
        if (null != hotAppDto.getIndustryTypeEnum()) {
            queryWrapper.eq("industry_type", hotAppDto.getIndustryTypeEnum().getValue());
        }
        Integer yearMonth = hotAppDto.getYearMonth();
        if (null == yearMonth){
            return null;
        }
        int year = yearMonth / 100;
        int month = yearMonth % 100;
        queryWrapper.eq("year", year).eq("month", month);

        queryWrapper.eq("rank_type", "1");
        queryWrapper.orderBy(true, false, "download_count");

        List<AppletStatistics> appletStatisticsList = appletStatisticsMapper.selectList(queryWrapper);
        List<String> appIdList = appletStatisticsList.stream().map(AppletStatistics::getAppId).collect(Collectors.toList());
        Map<String, EsAppInfo> esAppInfoList = batchFindEsAppByIds(appIdList);
        List<HotAppVo> hotAppVoList = appletStatisticsList.stream().map(appletStatistics -> convertToVo(appletStatistics, esAppInfoList.get(appletStatistics.getAppId()))).collect(Collectors.toList());
        /*Map<Integer,List<HotAppVo>> resultMap = hotAppVoList.stream().collect(Collectors.groupingBy(HotAppVo::getIndustryId));
        //排序
        Map<Integer, List<HotAppVo>> sortedMap = new LinkedHashMap<>();
        for (Integer key : orderList) {
            if (resultMap.containsKey(key)) {
                sortedMap.put(key, resultMap.get(key));
            }
        }*/
        return hotAppVoList.stream().collect(Collectors.groupingBy(HotAppVo::getIndustryId));
    }

    @Override
    public List<HotAppVo> detailList(HotAppDetailDto hotAppDetailDto) {
        StopWatch stopWatch=new StopWatch();
        stopWatch.start("detailList");
        QueryWrapper<AppletStatistics> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("industry_type", hotAppDetailDto.getIndustryType());
        Integer yearMonth = hotAppDetailDto.getYearMonth();
        if (null == yearMonth) {
            return null;
        }
        int year = yearMonth / 100;
        int month = yearMonth % 100;
        queryWrapper.eq("year", year).eq("month", month);

        queryWrapper.eq("rank_type", "1");
        queryWrapper.orderBy(true, false, "download_count");

        List<AppletStatistics> appletStatisticsList = appletStatisticsMapper.selectList(queryWrapper);
        stopWatch.stop();
        stopWatch.start("convertToVo");
        //批量查询
        List<String> appIdList = appletStatisticsList.stream().map(AppletStatistics::getAppId).collect(Collectors.toList());
        Map<String, EsAppInfo> esAppInfoList =batchFindEsAppByIds(appIdList);

        List<HotAppVo> hotAppVoList = appletStatisticsList.stream().map(appletStatistics -> convertToVo(appletStatistics, esAppInfoList.get(appletStatistics.getAppId()))).collect(Collectors.toList());
        stopWatch.stop();
        log.info("detailList耗时：{}",stopWatch.prettyPrint());
        return hotAppVoList;
    }

    @Override
    public List<CategoryTypeVo> categoryList(Integer yearMonth) {
        //根据年月返回分类
        int year = yearMonth / 100;
        int month = yearMonth % 100;
        if (year<=2026&&month<=4){
            //返回就分类
            return appletStatisticsMapper.queryOldCategoryList(year,month);
        }
        return appletStatisticsMapper.queryCategoryList(year,month,"1");
    }

    private HotAppVo convertToVo(AppletStatistics appletStatistics,EsAppInfo esAppInfo) {
        StopWatch stopWatch=new StopWatch();
        stopWatch.start("convertToVo");
        HotAppVo vo = new HotAppVo();
        BeanUtils.copyProperties(appletStatistics, vo);
        vo.setIndustryId(appletStatistics.getIndustryType());
        vo.setIndustryName(IndustryTypeEnum.getNameByValue(appletStatistics.getIndustryType()));
//        //应用在App Store、华为应用市场、小米应用市场、华为App、小米App、vivo、oppo、魅族、应用宝、百度、360、豌豆荚的评论分的平均值
//        Double avgCommentScore =  appChannelOnlyCommentMapper.getAvgCommentScore(appletStatistics.getAppId(),channelList);
//        //应用在App Store、华为应用市场、小米应用市场、华为App、小米App、vivo、oppo、魅族、应用宝、百度、360、豌豆荚的评论数之和
//        Long totalCommentSum = appChannelCommentSummaryMapper.getTotalCommentSum(appletStatistics.getAppId());
//        vo.setCommentInfo(totalCommentSum);
//        vo.setCommentScore(BigDecimal.valueOf(avgCommentScore)
//                .setScale(2, RoundingMode.HALF_UP)
//                .doubleValue());
        if (!"--".equals(appletStatistics.getReleaseDate())){
            vo.setReleaseDate(DateUtils.dateFormatConvert(appletStatistics.getReleaseDate()));
        }
        StopWatch esStopWatch=new StopWatch();
        esStopWatch.start("findEsAppById");
        //查询运营者开发者
//        EsAppInfo esAppInfo = findEsAppById(appletStatistics.getAppId());
        if (null != esAppInfo){
            if (null != esAppInfo.getBussinessSubjectId()){
                vo.setBusinessCompanyList(esAppInfo.getBussinessSubjectId().stream().map(entity -> {
                    CompanyEntityInfo companyEntityInfo = new CompanyEntityInfo();
                    BeanUtils.copyProperties(entity, companyEntityInfo);
                    return companyEntityInfo;
                }).collect(Collectors.toList()));
            }
            if (null != esAppInfo.getDevelopSubjectId()){
                vo.setDevelopCompanyList(esAppInfo.getDevelopSubjectId().stream().map(entity -> {
                    CompanyEntityInfo companyEntityInfo = new CompanyEntityInfo();
                    BeanUtils.copyProperties(entity, companyEntityInfo);
                    return companyEntityInfo;
                }).collect(Collectors.toList()));
            }
        }
        esStopWatch.stop();
        stopWatch.stop();
        log.info("convertToVo{},es{}",stopWatch.prettyPrint(),esStopWatch.prettyPrint());
        return vo;
    }

    public EsAppInfo findEsAppById(String appId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", appId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();
        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        if (search.hasSearchHits()) {
            return search.getSearchHits().get(0).getContent();
        }
        return null;
    }

    public Map<String, EsAppInfo> batchFindEsAppByIds(List<String> appIds) {
        if (appIds == null || appIds.isEmpty()) {
            return Collections.emptyMap();
        }

        // 使用termsQuery构建批量查询条件
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", appIds));

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .build();

        SearchHits<EsAppInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);

        // 处理搜索结果，构建ID到EsAppInfo的映射
        Map<String, EsAppInfo> result = new HashMap<>();
        if (searchHits.hasSearchHits()) {
            for (SearchHit<EsAppInfo> searchHit : searchHits) {
                EsAppInfo esAppInfo = searchHit.getContent();
                result.put(esAppInfo.getId(), esAppInfo);
            }
        }

        return result;
    }

}
