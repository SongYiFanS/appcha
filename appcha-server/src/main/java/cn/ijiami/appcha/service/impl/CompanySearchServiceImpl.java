package cn.ijiami.appcha.service.impl;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.NumberUtil;
import cn.ijiami.appcha.constant.EsFieldConstant;
import cn.ijiami.appcha.constant.EsInfoConstant;
import cn.ijiami.appcha.entity.*;
import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.appcha.service.EsCommonQueryService;
import cn.ijiami.appcha.service.IAppSearchService;
import cn.ijiami.appcha.service.ICompanySearchService;
import cn.ijiami.appcha.util.DateUtils;
import cn.ijiami.appcha.util.RsaUtil;
import cn.ijiami.common.dto.AppSearchDto;
import cn.ijiami.common.enums.CompanyExistStatusEnum;
import cn.ijiami.common.enums.company.detail.AppTypeEnum;
import cn.ijiami.common.search.CompanyDetail;
import cn.ijiami.common.search.IndustryEntityInfo;
import cn.ijiami.common.vo.CompanySearchCriteriaVo;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.service.impl.EsBaseServiceImpl;
import cn.zyn.framework.web.page.PageArgument;
import cn.zyn.framework.web.page.PageList;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.text.Text;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.SearchScrollHits;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 企业查询
 * @author dzy
 */
@Service
public class CompanySearchServiceImpl extends EsBaseServiceImpl<EsCompanyInfo> implements ICompanySearchService {

    @Autowired
    private IAppSearchService appSearchService;

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private EsCommonQueryService esCommonQueryService;

    @Autowired
    private RestHighLevelClient restHighLevelClient;
    @Autowired
    private IAppSearchService iAppSearchService;

    @Override
    public PageList<CompanyDetail> query(SearchSourceBuilder sourceBuilder,AppSearchDto appSearchDto) throws Exception {

        PageList<CompanyDetail> newPageList = new PageList<>();
        SearchRequest searchRequest = new SearchRequest();
        // 设置request要搜索的索引和类型
        searchRequest.indices("zy_masp_company_index");
        // 设置SearchSourceBuilder查询属性
        searchRequest.source(sourceBuilder);
        sourceBuilder.trackTotalHits(true);
        SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        HighlightBuilder highlighter = sourceBuilder.highlighter();

        List<HighlightBuilder.Field> fields = highlighter.fields();
        List<EsCompanyInfo> results = this.build(searchResponse, fields, EsCompanyInfo.class);
        org.elasticsearch.search.SearchHits hits = searchResponse.getHits();
        long total = hits.getTotalHits().value;

        PageList<EsCompanyInfo> pageList = new PageList<>();
        pageList.setTotal(total);
        pageList.setTotalPage((total + (long) appSearchDto.getRows() - 1L) / (long) appSearchDto.getRows());
        pageList.setList(results);

        if (pageList.getTotal() != 0) {
            List<EsCompanyInfo> esCompanyInfoList = pageList.getList();
            List<CompanyDetail> companyDetailList = new ArrayList<>();
            for (EsCompanyInfo esCompanyInfo : esCompanyInfoList) {
                if (StringUtils.isNotEmpty(esCompanyInfo.getMailbox()) && StringUtils.isEmpty(RsaUtil.rsaDecodeJs(esCompanyInfo.getMailbox()))) {
                    esCompanyInfo.setMailbox(RsaUtil.rsaEncryption(esCompanyInfo.getMailbox()));
                }
                if(StringUtils.isNotEmpty(esCompanyInfo.getRegistrationDate())){
                    esCompanyInfo.setRegistrationDate(DateUtils.dateFormatConvert(esCompanyInfo.getRegistrationDate()));
                }
                if(StringUtils.isNotEmpty(esCompanyInfo.getRegistrationCapital()) && esCompanyInfo.getRegistrationCapital().equals("个体工商户")){
                    esCompanyInfo.setRegistrationCapital("-");
                }
                CompanyDetail companyDetail = new CompanyDetail();
                BeanUtils.copyProperties(esCompanyInfo, companyDetail);
                List<EsCompanyAlias> usedNameList = esCompanyInfo.getUsedName();
                if(!CollectionUtils.isEmpty(usedNameList)){
                    List<String> matchedNames = usedNameList.stream()
                            .filter(alias -> alias.getName().contains(appSearchDto.getCompanyName()))
                            .map(EsCompanyAlias::getName)
                            .collect(Collectors.toList());
                    if(!matchedNames.isEmpty()){
                        companyDetail.setCompanyUsedName(String.join("、", matchedNames));
                    }
                }
                List<EsCompanyAppName> esCompanyAppNames = esCompanyInfo.getAppNameList();
                if(!CollectionUtils.isEmpty(esCompanyAppNames)){
                    Map<String, List<String>> allTypeName = new HashMap<>();
                    for (EsCompanyAppName esCompanyAppName : esCompanyAppNames) {
                        if(String.valueOf(AppTypeEnum.ANDROID.getValue()).equals(esCompanyAppName.getAppType())){
                            companyDetail.setAndroid(true);
                        } else if(String.valueOf(AppTypeEnum.IOS.getValue()).equals(esCompanyAppName.getAppType())){
                            companyDetail.setIos(true);
                        } else if(String.valueOf(AppTypeEnum.WECHAT.getValue()).equals(esCompanyAppName.getAppType())){
                            companyDetail.setPub(true);
                        }else if(String.valueOf(AppTypeEnum.WECHAT_APPLET.getValue()).equals(esCompanyAppName.getAppType())){
                            companyDetail.setMini(true);
                        }
                        List<String> newNameList = new ArrayList<>();
                        for(String name : esCompanyAppName.getName()){
                            if(name.contains(appSearchDto.getCompanyName())){
                                newNameList.add(name);
                            }
                        }
                        if(newNameList.size() > 0){
                            newNameList = newNameList.stream()
                                    .limit(5)
                                    .map(name -> {
                                        return name.indexOf("-") != -1 ? name.substring(0, name.lastIndexOf("-")) : name;
                                    })
                                    .collect(Collectors.toList());
                            allTypeName.put(esCompanyAppName.getAppType(), newNameList);
                        }
                    }
                    companyDetail.setAllTypeName(allTypeName);
                    iAppSearchService.countCompanyAppNum(companyDetail,esCompanyInfo.getId());
                }
                companyDetailList.add(companyDetail);
            }
            newPageList.setTotal(pageList.getTotal());
            newPageList.setTotalPage(pageList.getTotalPage());
            newPageList.setPageNum(appSearchDto.getPage());
            newPageList.setPageSize(appSearchDto.getRows());
            newPageList.setTotal(pageList.getTotal());
            newPageList.setList(companyDetailList);
        }
        return newPageList;
    }

    @Override
    public Map<String, List<CompanySearchCriteriaVo>> companySearchCriteria() {
        Map<String, List<CompanySearchCriteriaVo>> map = new HashMap<>();
        List<CompanySearchCriteriaVo> registrationCapitalList = new ArrayList<>();
        for(int i = 1; i < 6; i ++){
            CompanySearchCriteriaVo companySearchCriteriaVo = new CompanySearchCriteriaVo();
            companySearchCriteriaVo.setId(i);
            switch (i) {
                case 1 :
                    companySearchCriteriaVo.setValue("0万-100万");
                    break;
                case 2:
                    companySearchCriteriaVo.setValue("100万-200万");
                    break;
                case 3:
                    companySearchCriteriaVo.setValue("200万-500万");
                    break;
                case 4:
                    companySearchCriteriaVo.setValue("500万-1000万");
                    break;
                case 5:
                    companySearchCriteriaVo.setValue("1000万以上");
                    break;
                default:
                    break;
            }
            registrationCapitalList.add(companySearchCriteriaVo);
        }
        List<CompanySearchCriteriaVo> existStatusList = new ArrayList<>();
        for(int i = 1; i< 10; i++){
            //1-存续,2-在业,3-吊销,4-注销,5-迁入,6-迁出,7-停业,8-清算,9-其他
            CompanySearchCriteriaVo companySearchCriteriaVo = new CompanySearchCriteriaVo();
            companySearchCriteriaVo.setId(i);
            companySearchCriteriaVo.setValue(CompanyExistStatusEnum.getEnumName(i));
            existStatusList.add(companySearchCriteriaVo);
        }
        map.put("注册资本",registrationCapitalList);
        map.put("登记状态",existStatusList);
        return map;
    }

    private <T> List<T> build(SearchResponse searchResponse, List<HighlightBuilder.Field> fields, Class<T> clazz) {
        List<T> results = Lists.newArrayList();
        List<Map<String, Object>> list = Lists.newArrayList();
        for (org.elasticsearch.search.SearchHit hit : searchResponse.getHits().getHits()) {
            //原来的结果
            Map<String, Object> sourceAsMap = hit.getSourceAsMap();
            sourceAsMap.put("id", hit.getId());
            //解析高亮的字段
            //获取高亮字段
            Map<String, HighlightField> highlightFields = hit.getHighlightFields();
            for (HighlightBuilder.Field field : fields) {
                String fieldName = field.name();
                HighlightField content = highlightFields.get(fieldName);
                //将原来的字段替换为高亮字段即可
                if (content != null) {
                    String key = content.getName();
                    Text[] fragments = content.fragments();
                    if (key.contains(".")) {
                        String[] lastKeyArray = key.split("\\.");
                        List objs = Lists.newArrayList();
                        for (Text text : fragments) {
                            String text1 = text.string().replace("<span style='color:red'>", "").replace("</span>", "");

                            //处理list,类似(xx_list.xx_name)
                            List sources = (List) sourceAsMap.get(lastKeyArray[0]);
                            if (sources != null && sources.size() > 0) {
                                for (Object source : sources) {
                                    Map map = (Map) source;

                                    if (map.get(lastKeyArray[1]).equals(text1)) {
                                        map.put(lastKeyArray[1], text.string());
                                        objs.add(map);
                                        break;
                                    }
                                }
                            }
                        }
                        //替换成高亮显示的值
                        sourceAsMap.put(lastKeyArray[0], objs);
                    } else {
                        for (Text text : fragments) {
                            //替换成高亮显示的值
                            sourceAsMap.put(key, text.string());
                        }
                    }
                }
            }
            //转成驼峰
            sourceAsMap = MapUtil.toCamelCaseMap(sourceAsMap);
            list.add(sourceAsMap);
        }
        //转成需要的对象
        for (Map<String, Object> map : list) {
            T t = JSON.parseObject(JSON.toJSONString(map), clazz);
            results.add(t);
        }
        return results;
    }

    /**
     * 查询企业信息
     * @param searchQuery  查询条件对象
     * @param pageArgument 分页参数对象
     * @return
     * @throws ServiceException
     */
    @Override
    public PageList<CompanyDetail> pageQueryEsCompanyInfo(NativeSearchQuery searchQuery, PageArgument pageArgument) throws Exception {
        // 执行业务操作，添加数据对象
        PageList pageList = super.pageQuery(searchQuery, pageArgument, EsCompanyInfo.class);
        List<EsCompanyInfo> esCompanyInfoList = pageList.getList();
        List<CompanyDetail> companyInfoList = new ArrayList<>();
        if (null != esCompanyInfoList && 0 < esCompanyInfoList.size()) {
            for (EsCompanyInfo esCompanyInfo : esCompanyInfoList) {
                if (StringUtils.isNotEmpty(esCompanyInfo.getMailbox()) && StringUtils.isEmpty(RsaUtil.rsaDecodeJs(esCompanyInfo.getMailbox()))) {
                    esCompanyInfo.setMailbox(RsaUtil.rsaEncryption(esCompanyInfo.getMailbox()));
                }

                CompanyDetail companyDetail = new CompanyDetail();
                BeanUtils.copyProperties(esCompanyInfo, companyDetail);
                //V1.5 企业搜索结果页，将应用的数量和风险信息全部隐藏掉
//                    companyDetail.setAppCount(appSearchService.countCompanyAppNum(esCompanyInfo.getId()));
//                    Long android = appSearchService.countCompanyAppNum(esCompanyInfo.getId(), "1");
//                    if (android != null && android > 0) {
//                        companyDetail.setAndroid(true);
//                    }
//                    Long ios = appSearchService.countCompanyAppNum(esCompanyInfo.getId(), "2");
//                    if (ios != null && ios > 0) {
//                        companyDetail.setIos(true);
//                    }
//                    Long pub = appSearchService.countCompanyAppNum(esCompanyInfo.getId(), "3");
//                    if (pub != null && pub > 0) {
//                        companyDetail.setPub(true);
//                    }
//                    Long mini = appSearchService.countCompanyAppNum(esCompanyInfo.getId(), "4");
//                    if (mini != null && mini > 0) {
//                        companyDetail.setMini(true);
//                    }
                companyInfoList.add(companyDetail);
            }
//               companyInfoList = companyInfoList.stream().sorted(Comparator.comparing(CompanyDetail::getAppCount).reversed()).collect(Collectors.toList());
        }
        pageList.setList(companyInfoList);
        return pageList;
    }


    /**
     * 通过企业id查询企业基本信息
     * @param companyId
     * @return
     * @throws Exception
     */
    @Override
    public CompanyDetail findCompanyInfo(String companyId) throws Exception {

        EsCompanyInfo companyInfo = new EsCompanyInfo();
        companyInfo.setId(companyId);

        EsCompanyInfo esCompanyInfo = super.getById(companyInfo,EsCompanyInfo.class);
        if(esCompanyInfo == null){
            return null;
        }

        if(StringUtils.isNotEmpty(esCompanyInfo.getMailbox()) && StringUtils.isEmpty(RsaUtil.rsaDecodeJs(esCompanyInfo.getMailbox()))){
            esCompanyInfo.setMailbox(RsaUtil.rsaEncryption(esCompanyInfo.getMailbox()));
        }

        if(StringUtils.isNotEmpty(esCompanyInfo.getRegistrationDate())){
            esCompanyInfo.setRegistrationDate(DateUtils.dateFormatConvert(esCompanyInfo.getRegistrationDate()));
        }
        CompanyDetail companyDetail = new CompanyDetail();
        BeanUtils.copyProperties(esCompanyInfo,companyDetail);
        IndustryEntityInfo industryEntity = new IndustryEntityInfo();
        EconomyIndustryEntity economyIndustryEntity = esCompanyInfo.getEconomyIndustryInfo();
        if(null != economyIndustryEntity){
        	BeanUtils.copyProperties(economyIndustryEntity, industryEntity);
            companyDetail.setIndustryEntity(industryEntity);
        }

        // 同一个企业下相同相同应用名称合并，这里只查询指定的企业id
//        Long android = appSearchService.countCompanyAppNum(esCompanyInfo.getId(),"1");
//        Long ios = appSearchService.countCompanyAppNum(esCompanyInfo.getId(),"2");
        appSearchService.countCompanyAppNum(companyDetail, esCompanyInfo.getId());
        companyDetail.setAppCount(NumberUtil.add(companyDetail.getAndroidCount(), companyDetail.getIosCount(), companyDetail.getPubCount(), companyDetail.getMiniCount()).longValue());
        
        EsCompanyLifeIndex esCompanyLifeIndex = queryCompanyIndex(companyId);
        if(null != esCompanyLifeIndex) {
        	Double companyScoreValue = esCompanyLifeIndex.getCompanyScoreValue();
            if(Objects.nonNull(companyScoreValue)){
                // 根据企业得分计算排名,超过多少企业
                if(Objects.nonNull(esCompanyLifeIndex.getEconomyIndustryInfo())){
                    BigDecimal companyScoreRank = esCommonQueryService.calculateRankSelectIndustry(esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId(),"company_score_value",companyScoreValue,"company_score_value","", EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, EsInfoConstant.FILED_COMPANY_LIFE_INDEX,Boolean.TRUE);
                    companyDetail.setBrandExposureRank(companyScoreRank);
                }
            }
        }

        return companyDetail;
    }

    @Override
    public List<EsCompanyInfo> findCompanyInfoByCompanyIds(List<String> companyIds) {
        NativeSearchQuery query = new NativeSearchQueryBuilder()
                .withQuery(QueryBuilders.boolQuery()
                        .must(QueryBuilders.termsQuery("id", companyIds))
                )
                .build();
        SearchHits<EsCompanyInfo> hits = elasticsearchRestTemplate.search(query, EsCompanyInfo.class);
        return hits.stream().map(SearchHit::getContent).collect(Collectors.toList());
    }


    private EsCompanyLifeIndex queryCompanyIndex(String id) {
        BoolQueryBuilder packageBool = QueryBuilders.boolQuery();
        packageBool.must(QueryBuilders.termQuery("id.keyword", id));

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(packageBool).build();

        SearchHits<EsCompanyLifeIndex> searchHits = elasticsearchRestTemplate.search(searchQuery, EsCompanyLifeIndex.class);
        if (searchHits.hasSearchHits()) {
            return searchHits.getSearchHit(0).getContent();
        }
        return null;
    }



    /**
     * 离线查询企业
     */
    public void companyIndustryGrowth(){
        String[] fields = {"id","name","economy_industry_info"};
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        NativeSearchQuery searchQuery= new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(fields, null))
                //从0页开始查，每页50个结果
                .withPageable(PageRequest.of(0, 20))
                .build();
        try {
            SearchScrollHits<EsCompanyInfo> scroll = elasticsearchRestTemplate.searchScrollStart(600000,searchQuery, EsCompanyInfo.class, IndexCoordinates.of("zy_masp_company_index"));
            int i = 0;
            while (scroll.hasSearchHits()) {
                i++;
                if (i % 10 == 0) {
                    System.out.println("开始遍历第" + i + "页");
                }
                for(SearchHit<EsCompanyInfo> hit : scroll){
                    EsCompanyInfo esCompanyInfo = hit.getContent();
                    String companyId = esCompanyInfo.getId();



                }

                //取下一页，scrollId在es服务器上可能会发生变化，需要用最新的。发起continueScroll请求会重新刷新快照保留时间
                scroll = elasticsearchRestTemplate.searchScrollContinue(scroll.getScrollId(),600000, EsCompanyInfo.class,IndexCoordinates.of("zy_masp_company_index"));
            }
            List<String> scrollIdList = new ArrayList<>();
            scrollIdList.add(scroll.getScrollId());
            //及时释放es服务器资源
            elasticsearchRestTemplate.searchScrollClear(scrollIdList);;
        }catch (Exception e){
            e.printStackTrace();
        }

    }
}
