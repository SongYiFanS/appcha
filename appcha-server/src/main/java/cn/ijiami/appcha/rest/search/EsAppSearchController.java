package cn.ijiami.appcha.rest.search;

import cn.ijiami.appcha.constant.RedisStrConstant;
import cn.ijiami.appcha.entity.armp.category.CategoryNew;
import cn.ijiami.appcha.service.IAppSearchService;
import cn.ijiami.appcha.service.ICompanySearchService;
import cn.ijiami.appcha.service.IDigitalAssetService;
import cn.ijiami.common.dto.AppSearchDto;
import cn.ijiami.common.dto.CompanyAppDto;
import cn.ijiami.common.dto.DigitalAssetDto;
import cn.ijiami.common.enums.DigitalAssetTypeEnum;
import cn.ijiami.common.search.AppInfoDetail;
import cn.ijiami.common.search.CompanyDetail;
import cn.ijiami.common.vo.*;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.web.domain.OperateResult;
import cn.zyn.framework.web.domain.PageListResult;
import cn.zyn.framework.web.domain.PageTable;
import cn.zyn.framework.web.page.PageArgument;
import cn.zyn.framework.web.page.PageList;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.common.lucene.search.function.CombineFunction;
import org.elasticsearch.common.lucene.search.function.FunctionScoreQuery;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.functionscore.FunctionScoreQueryBuilder;
import org.elasticsearch.index.query.functionscore.ScoreFunctionBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.sort.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/es/appsearch")
@Api(value = "/es/appsearch", tags = "应用查")
public class EsAppSearchController {

    private static final Logger logger = LoggerFactory.getLogger(EsAppSearchController.class);

    @Autowired
    private IAppSearchService appSearchService;
    @Autowired
    private ICompanySearchService companySearchService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private IDigitalAssetService iDigitalAssetService;

    private String[] FIELDS = {"id","app_type","all_channel_down_total","is_off_shelf","latest_version_last_publish_time","logo_path","status","category_list","economy_industry_info","package_language","name","latest_version","introduction","develop_subject_id","bussiness_subject_id","version_count","latest_publish_time","account_original_id","channel_list"};

    @ApiOperation(value = "应用查列表", notes = "应用查列表")
    @RequestMapping(value = "/appList", method = RequestMethod.POST)
    @ResponseBody
    public PageListResult<AppSearchVo> appList(@RequestBody AppSearchDto appSearchDto) {
        PageList<AppSearchVo> pageList = new PageList<>();
        PageListResult<AppSearchVo> result = new PageListResult<>();
        PageTable<AppSearchVo> pageTable = new PageTable<>();

        String name = "";
        if(StringUtils.isNotEmpty(appSearchDto.getName()) || StringUtils.isNotEmpty(appSearchDto.getAppName())){
            if(StringUtils.isNotEmpty(appSearchDto.getName())){
                name = appSearchDto.getName();
            }else if(StringUtils.isNotEmpty(appSearchDto.getAppName())){
                name = appSearchDto.getAppName();
            }
//            boolQueryBuilder.must(QueryBuilders.existsQuery("account_original_id"));
//            boolQueryBuilder.must(QueryBuilders.termsQuery("app_type","2"));
//            boolQueryBuilder.must(QueryBuilders.wildcardQuery("name.keyword","*"+name+"*"));
//        }else if(StringUtils.isNotEmpty(appSearchDto.getPackageName())){
//            boolQueryBuilder.must(QueryBuilders.existsQuery("account_original_id"));
//            boolQueryBuilder.must(QueryBuilders.termsQuery("app_type","2"));
//            boolQueryBuilder.must(QueryBuilders.termsQuery("package_name.keyword",appSearchDto.getPackageName()));
//        }else if(StringUtils.isNotEmpty(appSearchDto.getPackageMd5())){
        }else {
            result.setSuccess(false);
            result.setErrorMsg("参数异常");
            pageTable.setPageData(pageList);
            result.setData(pageTable);
            return result;
        }
//        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
//                .withQuery(boolQueryBuilder)
//                .withSourceFilter(new FetchSourceFilter(FIELDS, null))
//                .build();
//
//        PageArgument pageArgument = new PageArgument();
//        pageArgument.setPage(appSearchDto.getPage()-1);
//        pageArgument.setRows(appSearchDto.getRows());
        try{
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            FunctionScoreQueryBuilder functionScoreQuery = assembleAppQueryParam(boolQueryBuilder, name, appSearchDto);

            searchSourceBuilder.query(functionScoreQuery);
            HighlightBuilder highlightBuilder = new HighlightBuilder();
            highlightBuilder.field("name");
            //前缀后缀
            highlightBuilder.preTags("<span style='color:red'>");
            highlightBuilder.postTags("</span>");

            // 设置排序
            searchSourceBuilder.sort(new ScoreSortBuilder().order(SortOrder.DESC));
            searchSourceBuilder.sort(SortBuilders.fieldSort("modify_time").order(SortOrder.DESC));
            searchSourceBuilder.from((appSearchDto.getPage() - 1) * appSearchDto.getRows()).size(appSearchDto.getRows());
            searchSourceBuilder.highlighter(highlightBuilder);

            pageList = appSearchService.list(searchSourceBuilder,appSearchDto);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            result.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            result.setSuccess(false);
        }
        pageTable.setPageData(pageList);
        result.setData(pageTable);
        return result;
    }


    @ApiOperation(value = "应用数", notes = "应用数")
    @RequestMapping(value = "/searchCount", method = RequestMethod.POST)
    @ResponseBody
    public OperateResult<AppSearchCountVo> searchCount(@RequestBody AppSearchDto appSearchDto){
        OperateResult<AppSearchCountVo> operateResult = new OperateResult<>();

        String name = "";
        if(StringUtils.isNotEmpty(appSearchDto.getName()) || StringUtils.isNotEmpty(appSearchDto.getAppName())){
            if(StringUtils.isNotEmpty(appSearchDto.getName())){
                name = appSearchDto.getName();
            }else if(StringUtils.isNotEmpty(appSearchDto.getAppName())){
                name = appSearchDto.getAppName();
            }
        }else {
            operateResult.setSuccess(false);
            operateResult.setErrorMsg("参数异常");
            return operateResult;
        }
        try {
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            appSearchDto.setIsNormal(null);
            FunctionScoreQueryBuilder functionScoreQuery = assembleAppQueryParam(boolQueryBuilder, name, appSearchDto);
            searchSourceBuilder.query(functionScoreQuery);
            // 执行查询业务操作
            Long allCount =  appSearchService.searchCount(searchSourceBuilder);
            appSearchDto.setIsNormal("1");
            BoolQueryBuilder normalQueryBuilder = QueryBuilders.boolQuery();
            SearchSourceBuilder normalSearchSourceBuilder = new SearchSourceBuilder();
            FunctionScoreQueryBuilder functionScoreQuery1 = assembleAppQueryParam(normalQueryBuilder, name, appSearchDto);
            normalSearchSourceBuilder.query(functionScoreQuery1);
            Long normalCount =  appSearchService.searchCount(normalSearchSourceBuilder);
            appSearchDto.setIsNormal("2");
            BoolQueryBuilder exceptionQueryBuilder = QueryBuilders.boolQuery();
            SearchSourceBuilder exceptionSearchSourceBuilder = new SearchSourceBuilder();
            FunctionScoreQueryBuilder functionScoreQuery2 = assembleAppQueryParam(exceptionQueryBuilder, name, appSearchDto);
            exceptionSearchSourceBuilder.query(functionScoreQuery2);
            Long exceptionCount =  appSearchService.searchCount(exceptionSearchSourceBuilder);
            AppSearchCountVo appSearchCountVo = new AppSearchCountVo();
            appSearchCountVo.setAllCount(allCount);
            appSearchCountVo.setNormalCount(normalCount);
            appSearchCountVo.setExceptionCount(exceptionCount);
            operateResult.setData(appSearchCountVo);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }


    @ApiOperation(value = "分页查询企业信息", notes = "分页查询企业信息")
    @RequestMapping(value = "/companyList", method = RequestMethod.POST)
    @ResponseBody
    public PageListResult<CompanyDetail> companyList(@RequestBody AppSearchDto appSearchDto) {
        if (logger.isDebugEnabled()) {
            logger.debug("Execute CompanyEsRest queryCompanyInfo begin.");
        }

        PageList<CompanyDetail> pageList = new PageList<>();
        PageListResult<CompanyDetail> result = new PageListResult<>();
        PageTable<CompanyDetail> pageTable = new PageTable<>();

        String name = "";
        if(StringUtils.isNotEmpty(appSearchDto.getName()) || StringUtils.isNotEmpty(appSearchDto.getCompanyName())){
            if(StringUtils.isNotEmpty(appSearchDto.getName())){
                name = appSearchDto.getName();
            }else if(StringUtils.isNotEmpty(appSearchDto.getCompanyName())){
                name = appSearchDto.getCompanyName();
            }
        }else {
            result.setSuccess(false);
            result.setErrorMsg("参数异常");
            pageTable.setPageData(pageList);
            result.setData(pageTable);
            return result;
        }

        try {
//            List<EsAggSearchVo> esAggSearchVoList = appSearchService.aggCompanyApp(name);
//            List<CompanyDetail> companyDetailList = new ArrayList<>();
//            List<String> idList = new ArrayList<>();
//            int i = 0;
//            if(esAggSearchVoList.size() > 0){
//                String companyName = name;
//                esAggSearchVoList = esAggSearchVoList.stream().filter(esAggSearchVo -> esAggSearchVo.getName().contains(companyName)).collect(Collectors.toList());
//                if(esAggSearchVoList.size() > appSearchDto.getRows()){
//                    i = esAggSearchVoList.size() / appSearchDto.getRows();
//                    esAggSearchVoList = esAggSearchVoList.subList(0,i*appSearchDto.getRows());
//                    idList = esAggSearchVoList.stream().map(EsAggSearchVo::getId).collect(Collectors.toList());
//                    if(appSearchDto.getPage() <= i){
//                        List<String> resultIdList = idList.subList((appSearchDto.getPage() -1) * appSearchDto.getRows(),appSearchDto.getPage() * appSearchDto.getRows());
//                        for(String id : resultIdList){
//                            companyDetailList.add(companySearchService.findCompanyInfo(id));
//                        }
//                    }
//                }
//            }
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            FunctionScoreQueryBuilder functionScoreQuery = assembleQueryParam(boolQueryBuilder, name, appSearchDto);
//            if(idList.size() > 0){
//                boolQueryBuilder.mustNot(QueryBuilders.termsQuery("_id",idList));
//            }

//            NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
//                    .withQuery(boolQueryBuilder).withSorts()
//                    .build();
//
            searchSourceBuilder.query(functionScoreQuery);
            HighlightBuilder highlightBuilder = new HighlightBuilder();
            highlightBuilder.field("name");
            //前缀后缀
            highlightBuilder.preTags("<span style='color:red'>");
            highlightBuilder.postTags("</span>");

            // 设置排序
            searchSourceBuilder.sort(new ScoreSortBuilder().order(SortOrder.DESC));
            searchSourceBuilder.sort(SortBuilders.fieldSort("all_app_download_count").order(SortOrder.DESC));
            searchSourceBuilder.sort(SortBuilders.fieldSort("registration_date.keyword").order(SortOrder.ASC));
//            PageArgument pageArgument = new PageArgument();
//            if(appSearchDto.getPage() > i && i > 0) {
//                pageArgument.setPage(appSearchDto.getPage() - i - 1);
//            }else {
//                pageArgument.setPage(appSearchDto.getPage() - 1);
//            }
//            pageArgument.setRows(appSearchDto.getRows());

//            Boolean flag = appSearchDto.getPage() > i;
            searchSourceBuilder.from((appSearchDto.getPage() - 1) * appSearchDto.getRows()).size(appSearchDto.getRows());
            searchSourceBuilder.highlighter(highlightBuilder);

            // 执行查询业务操作
            pageList = companySearchService.query(searchSourceBuilder,appSearchDto);
//            if(appSearchDto.getPage() <= i && companyDetailList.size() > 0){
//                pageList.setList(companyDetailList);
//            }
//            pageList.setTotal(pageList.getTotal() + i * appSearchDto.getRows());
//            if(appSearchDto.getPage() > i && i > 0) {
//                pageList.setPageNum(pageList.getPageNum() + i + 1);
//            }else {
//                pageList.setPageNum(pageList.getPageNum() + 1);
//            }
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            result.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            result.setSuccess(false);
        }

        pageTable.setPageData(pageList);
        result.setData(pageTable);
        return result;
    }

    @ApiOperation(value = "企业搜索条件", notes = "企业搜索条件")
    @RequestMapping(value = "/companySearchCriteria", method = RequestMethod.GET)
    @ResponseBody
    public OperateResult<Map<String,List<CompanySearchCriteriaVo>>> companySearchCriteria() {
        OperateResult<Map<String,List<CompanySearchCriteriaVo>>> operateResult = new OperateResult<>();
        try {
            // 执行查询业务操作
            Map<String,List<CompanySearchCriteriaVo>> companySearchCriteriaVo = companySearchService.companySearchCriteria();
            operateResult.setData(companySearchCriteriaVo);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }

    @ApiOperation(value = "应用功能分类树", notes = "应用功能分类树")
    @RequestMapping(value = "/categoryTree", method = RequestMethod.GET)
    @ResponseBody
    public OperateResult<List<CategoryNew>> categoryTree(){
        OperateResult<List<CategoryNew>> operateResult = new OperateResult<>();
        try {
            // 执行查询业务操作
            List<CategoryNew> categoryTreeList = appSearchService.categoryTree();
            operateResult.setData(categoryTreeList);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }


    /**
     * 通用字段查询
     */
    public FunctionScoreQueryBuilder assembleAppQueryParam(BoolQueryBuilder boolQueryBuilder,String name,AppSearchDto appSearchDto) {
        if(StringUtils.isNotEmpty(appSearchDto.getAppType())){
            boolQueryBuilder.must(QueryBuilders.termQuery("app_type",appSearchDto.getAppType()));
        }else{
            boolQueryBuilder.must(QueryBuilders.termsQuery("app_type","1","2"));
        }
        //1、近两年有更新应用
        LocalDate localDate = LocalDate.now();
        LocalDate oldDate =  localDate.plusYears(-2);
        if(StringUtils.isNotEmpty(appSearchDto.getIsNormal()) &&"1".equals(appSearchDto.getIsNormal())){
            boolQueryBuilder.must(QueryBuilders.rangeQuery("latest_version_last_publish_time").gt(oldDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).format("yyyy-MM-dd"));
            //2、有开发主体和运营主体
            BoolQueryBuilder devBussinessBuilder = QueryBuilders.boolQuery();
            devBussinessBuilder.should(QueryBuilders.nestedQuery("develop_subject_id",QueryBuilders.existsQuery("develop_subject_id.id"),ScoreMode.None));
            devBussinessBuilder.should(QueryBuilders.nestedQuery("bussiness_subject_id",QueryBuilders.existsQuery("bussiness_subject_id.id"),ScoreMode.None));
            boolQueryBuilder.must(devBussinessBuilder);
            //3、在架
            boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        }else if(StringUtils.isNotEmpty(appSearchDto.getIsNormal()) && "2".equals(appSearchDto.getIsNormal())){
            BoolQueryBuilder should = QueryBuilders.boolQuery();
            should.should(QueryBuilders.rangeQuery("latest_version_last_publish_time").lte(oldDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).format("yyyy-MM-dd"));
            should.should(QueryBuilders.termQuery("is_off_shelf", 1));
            BoolQueryBuilder devCompanyBool = QueryBuilders.boolQuery();
            devCompanyBool.mustNot(QueryBuilders.nestedQuery("develop_subject_id",QueryBuilders.existsQuery("develop_subject_id.id"),ScoreMode.None));
            BoolQueryBuilder bussCompanyBool = QueryBuilders.boolQuery();
            bussCompanyBool.mustNot(QueryBuilders.nestedQuery("bussiness_subject_id",QueryBuilders.existsQuery("bussiness_subject_id.id"),ScoreMode.None));
            should.should(devCompanyBool);
            should.should(bussCompanyBool);
            boolQueryBuilder.must(should);
        }

        if(appSearchDto.getCategoryName() != null){
            boolQueryBuilder.must(QueryBuilders.nestedQuery("category_list",QueryBuilders.termsQuery("category_list.id.keyword",appSearchDto.getCategoryName()),ScoreMode.None));
        }
        BoolQueryBuilder nameBoolQuery = QueryBuilders.boolQuery();
        // should条件1: 应用name精确匹配
        nameBoolQuery.should(
                QueryBuilders.termQuery("name.keyword", name).caseInsensitive(true));
        //should条件2: 应用name的模糊匹配
        nameBoolQuery.should(
                QueryBuilders.wildcardQuery("name.keyword","*" + name + "*"));
        boolQueryBuilder.must(nameBoolQuery);
        //定义评分函数
        FunctionScoreQueryBuilder.FilterFunctionBuilder[] functions = new FunctionScoreQueryBuilder.FilterFunctionBuilder[2];
        // 构建组合查询：主名字段精确匹配 OR 曾用名字段嵌套匹配
        functions[0] = new FunctionScoreQueryBuilder.FilterFunctionBuilder(
                QueryBuilders.termQuery("name.keyword", name).caseInsensitive(true),
                ScoreFunctionBuilders.weightFactorFunction(100f));
        functions[1] = new FunctionScoreQueryBuilder.FilterFunctionBuilder(
                QueryBuilders.wildcardQuery("name.keyword", "*" + name + "*"),
                ScoreFunctionBuilders.weightFactorFunction(10f));
        // 3. 构建函数评分查询
        FunctionScoreQueryBuilder functionScoreQuery = QueryBuilders.functionScoreQuery(
                boolQueryBuilder,  // 基础查询
                functions   // 评分函数数组
        ).scoreMode(FunctionScoreQuery.ScoreMode.SUM)  // 多个函数分数相加
                .boostMode(CombineFunction.REPLACE);  // 原始分数 × 函数分数
        return functionScoreQuery;
    }




    /**
     * 通用字段查询
     */
    public FunctionScoreQueryBuilder assembleQueryParam(BoolQueryBuilder boolQueryBuilder,String name,AppSearchDto appSearchDto) {
        boolQueryBuilder.must(QueryBuilders.termQuery("logic_delete", "0"));
        boolQueryBuilder.must(QueryBuilders.existsQuery("all_app_download_count"));
        if(appSearchDto.getExistStatus() != null){
            boolQueryBuilder.must(QueryBuilders.termsQuery("exist_status",appSearchDto.getExistStatus()));
        }else {
            boolQueryBuilder.mustNot(QueryBuilders.termQuery("exist_status", "4"));
        }
        if(appSearchDto.getRegistrationCapital() != null){
            List<Integer> list = appSearchDto.getRegistrationCapital();
            BoolQueryBuilder builder = QueryBuilders.boolQuery();
            for(Integer capital : list){
                switch (capital) {
                    case 1 :
                        builder.should(QueryBuilders.rangeQuery("registration_capital_number").lt(1000000));
                        break;
                    case 2:
                        builder.should(QueryBuilders.rangeQuery("registration_capital_number").gte(1000000).lt(2000000));
                        break;
                    case 3:
                        builder.should(QueryBuilders.rangeQuery("registration_capital_number").gte(2000000).lt(5000000));
                        break;
                    case 4:
                        builder.should(QueryBuilders.rangeQuery("registration_capital_number").gte(5000000).lt(10000000));
                        break;
                    case 5:
                        builder.should(QueryBuilders.rangeQuery("registration_capital_number").gte(10000000));
                        break;
                    case 6:
                        BoolQueryBuilder startEndQueryBuilder = QueryBuilders.boolQuery();
                        if(appSearchDto.getStartRegistrationCapital() != null){
                            startEndQueryBuilder.must(QueryBuilders.rangeQuery("registration_capital_number").gte(appSearchDto.getStartRegistrationCapital() * 10000));
                        }
                        if(appSearchDto.getEndRegistrationCapital() != null){
                            startEndQueryBuilder.must(QueryBuilders.rangeQuery("registration_capital_number").lt(appSearchDto.getEndRegistrationCapital() * 10000));
                        }
                        builder.should(startEndQueryBuilder);
                        break;
                    default:
                        break;
                }
                boolQueryBuilder.must(builder);
            }
        }
        BoolQueryBuilder nestedBoolQuery = QueryBuilders.boolQuery();
        // should条件1: 嵌套查询 - 应用app_name_list.name精确匹配
        nestedBoolQuery.should(
                QueryBuilders.nestedQuery("app_name_list",
                        QueryBuilders.termQuery("app_name_list.name.keyword", name).caseInsensitive(true),
                        ScoreMode.None));
        // should条件2: 企业name字段精确匹配
        nestedBoolQuery.should(
                QueryBuilders.termQuery("name.keyword", name).caseInsensitive(true));
        nestedBoolQuery.should(
                QueryBuilders.nestedQuery("used_name",
                        QueryBuilders.termQuery("used_name.name.keyword", name).caseInsensitive(true),
                        ScoreMode.None));
        //should条件3: 应用name的模糊匹配
        nestedBoolQuery.should(
                QueryBuilders.nestedQuery("app_name_list",
                        QueryBuilders.wildcardQuery("app_name_list.name.keyword", "*" + name + "*"),
                        ScoreMode.None));
        // should条件4: 企业name字段模糊匹配
        nestedBoolQuery.should(
                QueryBuilders.wildcardQuery("name.keyword","*" + name + "*"));
        nestedBoolQuery.should(
                QueryBuilders.nestedQuery("used_name",
                        QueryBuilders.wildcardQuery("used_name.name.keyword", "*" + name + "*"),
                        ScoreMode.None));
        boolQueryBuilder.must(nestedBoolQuery);
        //定义评分函数
        FunctionScoreQueryBuilder.FilterFunctionBuilder[] functions = new FunctionScoreQueryBuilder.FilterFunctionBuilder[4];
        functions[0] = new FunctionScoreQueryBuilder.FilterFunctionBuilder(
                QueryBuilders.nestedQuery("app_name_list",
                        QueryBuilders.termQuery("app_name_list.name.keyword", name).caseInsensitive(true),
                        ScoreMode.None),
                ScoreFunctionBuilders.weightFactorFunction(1000f));
        // 构建组合查询：主名字段精确匹配 OR 曾用名字段嵌套匹配
        BoolQueryBuilder combinedQuery = QueryBuilders.boolQuery()
                .should(QueryBuilders.termQuery("name.keyword", name).caseInsensitive(true))
                .should(QueryBuilders.nestedQuery("used_name",
                        QueryBuilders.termQuery("used_name.name.keyword", name).caseInsensitive(true),
                        ScoreMode.None));
        functions[1] = new FunctionScoreQueryBuilder.FilterFunctionBuilder(
                combinedQuery,
                ScoreFunctionBuilders.weightFactorFunction(100f));
        functions[2] = new FunctionScoreQueryBuilder.FilterFunctionBuilder(
                QueryBuilders.nestedQuery("app_name_list",
                        QueryBuilders.wildcardQuery("app_name_list.name.keyword", "*" + name + "*"),
                        ScoreMode.None),
                ScoreFunctionBuilders.weightFactorFunction(10f));
        // 构建组合查询：企业名字模糊匹配 OR 曾用名字段模糊匹配
        BoolQueryBuilder companyQuery = QueryBuilders.boolQuery()
                .should(QueryBuilders.wildcardQuery("name.keyword","*" + name + "*"))
                .should( QueryBuilders.nestedQuery("used_name",
                        QueryBuilders.wildcardQuery("used_name.name.keyword", "*" + name + "*"),
                        ScoreMode.None));
        functions[3] = new FunctionScoreQueryBuilder.FilterFunctionBuilder(
                companyQuery,
                ScoreFunctionBuilders.weightFactorFunction(1f));

        // 3. 构建函数评分查询
        FunctionScoreQueryBuilder functionScoreQuery = QueryBuilders.functionScoreQuery(
                boolQueryBuilder,  // 基础查询
                functions   // 评分函数数组
        ).scoreMode(FunctionScoreQuery.ScoreMode.SUM)  // 多个函数分数相加
                .boostMode(CombineFunction.REPLACE);  // 原始分数 × 函数分数
        return functionScoreQuery;
    }


    @ApiOperation(value = "查询企业基本信息", notes = "查询企业基本信息")
    @GetMapping(value = "/find/{id}")
    @ResponseBody
    public OperateResult<CompanyDetail> findCompanyInfo(@PathVariable("id") String id) {
        OperateResult<CompanyDetail> response = new OperateResult<>();
        if(StringUtils.isBlank(id)){
            response.setSuccess(false);
            response.setErrorCode("参数为空");
            return response;
        }

        CompanyDetail companyDetail = null;
        try {
            companyDetail = companySearchService.findCompanyInfo(id);
            if(companyDetail == null){
                throw new ServiceException("未查询到企业信息");
            }
            response.setData(companyDetail);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setErrorMsg("未查询到企业信息");
            e.printStackTrace();
        }

        return response;
    }

    @ApiOperation(value = "查询应用基本信息", notes = "查询应用基本信息")
    @GetMapping(value = "/find/app/{id}")
    @ResponseBody
    public OperateResult<AppInfoDetail> findAppInfo(@PathVariable("id") String id) {
        OperateResult<AppInfoDetail> response = new OperateResult<>();
        if(StringUtils.isBlank(id)){
            response.setSuccess(false);
            response.setErrorCode("参数为空");
            return response;
        }
        AppInfoDetail appInfoDetail = null;
        try {
            appInfoDetail = appSearchService.findAppInfo(id);
            if(appInfoDetail == null){
                throw new ServiceException("未查询到应用信息");
            }
            response.setData(appInfoDetail);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setErrorMsg("未查询到企业信息");
            e.printStackTrace();
        }

        return response;
    }

    @ApiOperation(value = "分页查询企业下应用信息", notes = "分页查询企业下应用信息")
    @RequestMapping(value = "/companyAppList", method = RequestMethod.POST)
    @ResponseBody
    public PageListResult<CompanyAppVo> companyAppList(@RequestBody CompanyAppDto companyAppDto) {
        if (Objects.nonNull(DigitalAssetTypeEnum.getItem(Integer.valueOf(companyAppDto.getAppType())))) {
            DigitalAssetDto digitalAssetDto = new DigitalAssetDto();
            digitalAssetDto.setCompanyId(companyAppDto.getId());
            digitalAssetDto.setPage(companyAppDto.getPage());
            digitalAssetDto.setRows(companyAppDto.getRows());
            digitalAssetDto.setDigitalAssetType(Integer.valueOf(companyAppDto.getAppType()));
            return iDigitalAssetService.pageList(digitalAssetDto);
        }

        PageList<CompanyAppVo> pageList = new PageList<>();
        PageListResult<CompanyAppVo> result = new PageListResult<>();
        PageTable<CompanyAppVo> pageTable = new PageTable<>();

        if(companyAppDto == null || StringUtils.isEmpty(companyAppDto.getId()) || StringUtils.isEmpty(companyAppDto.getAppType())){
            result.setSuccess(false);
            result.setErrorCode("参数为空");
            return result;
        }
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type",companyAppDto.getAppType()));
        // 新增应用在架的条件
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termsQuery("develop_subject_id.id", companyAppDto.getId()), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termsQuery("bussiness_subject_id.id", companyAppDto.getId()), ScoreMode.None));
        boolQueryBuilder.must(should);
        // TODO 同一个企业下相同相同应用名称合并，这里只查询指定的企业id
        Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + companyAppDto.getId());
        if(CollectionUtils.isEmpty(members)) {
        	appSearchService.aggsSameName(companyAppDto.getId());
        	members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + companyAppDto.getId());
        }
        if (!"3".equals(companyAppDto.getAppType()) && !"4".equals(companyAppDto.getAppType())) {
            if (CollectionUtils.isEmpty(members)) {
                //如何没有符合条件的Id，这里一条也不让查询出来
                boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword",
                        "."));
            } else {
                boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", members));
            }
        }
        SortBuilder builder = new FieldSortBuilder("all_channel_down_total");
        builder.order(SortOrder.DESC);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).withSourceFilter(new FetchSourceFilter(FIELDS, null)).withSort(builder).build();

        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(companyAppDto.getPage()-1);
        pageArgument.setRows(companyAppDto.getRows());

        try {
            // 执行查询业务操作
            pageList = appSearchService.companyAppList(searchQuery, pageArgument);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            result.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            result.setSuccess(false);
        }

        pageTable.setPageData(pageList);
        pageTable.setTotalCount(pageList.getTotal());
        result.setData(pageTable);
        return result;
    }

    @ApiOperation(value = "分页查询企业负面风险信息", notes = "分页查询企业负面风险信息")
    @RequestMapping(value = "/companyDownsideRiskList", method = RequestMethod.POST)
    @ResponseBody
    public PageListResult<DownsideRiskVo> companyDownsideRiskList(@RequestBody CompanyAppDto companyAppDto) {

        PageList<DownsideRiskVo> pageList = new PageList<>();
        PageListResult<DownsideRiskVo> result = new PageListResult<>();
        PageTable<DownsideRiskVo> pageTable = new PageTable<>();
        if(companyAppDto == null || StringUtils.isEmpty(companyAppDto.getId())){
            result.setSuccess(false);
            result.setErrorCode("参数为空");
            return result;
        }

        try {
            // 执行查询业务操作
            pageList = appSearchService.companyDownsideRiskList(companyAppDto);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            result.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            result.setSuccess(false);
        }

        pageTable.setPageData(pageList);
        result.setData(pageTable);
        return result;
    }

    @ApiOperation(value = "分页查询企业通报风险信息", notes = "分页查询企业通报风险信息")
    @RequestMapping(value = "/companyBulletinList", method = RequestMethod.POST)
    @ResponseBody
    public PageListResult<BulletinAppVo> companyBulletinList(@RequestBody CompanyAppDto companyAppDto) {
        PageList<BulletinAppVo> pageList = new PageList<>();
        PageListResult<BulletinAppVo> result = new PageListResult<>();
        PageTable<BulletinAppVo> pageTable = new PageTable<>();
        if(companyAppDto == null || StringUtils.isEmpty(companyAppDto.getId())){
            result.setSuccess(false);
            result.setErrorCode("参数为空");
            return result;
        }

        try {
            // 执行查询业务操作
            pageList = appSearchService.companyBulletinList(companyAppDto);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            result.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            result.setSuccess(false);
        }

        pageTable.setPageData(pageList);
        pageTable.setTotalCount(pageList.getTotal());
        result.setData(pageTable);
        return result;
    }


    @ApiOperation(value = "分页查询企业运营风险信息", notes = "分页查询企业运营风险信息")
    @RequestMapping(value = "/businessRiskList", method = RequestMethod.POST)
    @ResponseBody
    public PageListResult<BusinessRiskVo> businessRiskList(@RequestBody CompanyAppDto companyAppDto) {

        PageList<BusinessRiskVo> pageList = new PageList<>();
        PageListResult<BusinessRiskVo> result = new PageListResult<>();
        PageTable<BusinessRiskVo> pageTable = new PageTable<>();

        if(companyAppDto == null || StringUtils.isEmpty(companyAppDto.getId()) || StringUtils.isEmpty(companyAppDto.getAppType())){
            result.setSuccess(false);
            result.setErrorCode("参数为空");
            return result;
        }

        try {
            // 执行查询业务操作
            pageList = appSearchService.businessRiskList(companyAppDto);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            result.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            result.setSuccess(false);
        }

        pageTable.setPageData(pageList);
        result.setData(pageTable);
        return result;
    }

    @ApiOperation(value = "应用安全规范", notes = "应用安全规范")
    @RequestMapping(value = "/appSafeStandard", method = RequestMethod.POST)
    @ResponseBody
    public OperateResult<AppSafeStandardVo> appSafeStandard(@RequestBody CompanyAppDto companyAppDto){
        OperateResult<AppSafeStandardVo> operateResult = new OperateResult<>();
        if(companyAppDto == null || StringUtils.isEmpty(companyAppDto.getId())){
            operateResult.setSuccess(false);
            operateResult.setErrorCode("参数为空");
            return operateResult;
        }
        try{
            AppSafeStandardVo appSafeStandardVo = appSearchService.appSafeStandard(companyAppDto.getId());
            operateResult.setData(appSafeStandardVo);
        }catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }

    @ApiOperation(value = "企业大事件", notes = "企业大事件")
    @RequestMapping(value = "/companyBigEvent", method = RequestMethod.POST)
    @ResponseBody
    public OperateResult<List<FirstAppPublishVo>> companyBigEvent(@RequestBody CompanyAppDto companyAppDto) {

        OperateResult<List<FirstAppPublishVo>> operateResult = new OperateResult<>();
        if(companyAppDto == null || StringUtils.isEmpty(companyAppDto.getId())){
            operateResult.setSuccess(false);
            operateResult.setErrorCode("参数为空");
            return operateResult;
        }

        try {
            // 执行查询业务操作
            List<FirstAppPublishVo> firstAppPublishVoList = appSearchService.companyBigEvent(companyAppDto.getId());
            operateResult.setData(firstAppPublishVoList);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }



    @ApiOperation(value = "企业应用变更", notes = "企业应用变更")
    @RequestMapping(value = "/companyAppChange", method = RequestMethod.POST)
    @ResponseBody
    public PageListResult<CompanyAppChangeVo> companyAppChange(@RequestBody CompanyAppDto companyAppDto) {
        PageList<CompanyAppChangeVo> pageList = new PageList<>();
        PageListResult<CompanyAppChangeVo> result = new PageListResult<>();
        PageTable<CompanyAppChangeVo> pageTable = new PageTable<>();

        if(companyAppDto == null || StringUtils.isEmpty(companyAppDto.getId())) {
            result.setSuccess(false);
            result.setErrorCode("参数为空");
            return result;
        }

        try {
            // 执行查询业务操作
            pageList = appSearchService.companyAppChange(companyAppDto);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            result.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            result.setSuccess(false);
        }

        pageTable.setPageData(pageList);
        result.setData(pageTable);
        return result;
    }


    @ApiOperation(value = "企业知识产权", notes = "企业知识产权")
    @RequestMapping(value = "/companyKnowledge", method = RequestMethod.POST)
    @ResponseBody
    public PageListResult<CompanyKnowledgeVo> companyKnowledge(@RequestBody CompanyAppDto companyAppDto) {

        PageList<CompanyKnowledgeVo> pageList = new PageList<>();
        PageListResult<CompanyKnowledgeVo> result = new PageListResult<>();
        PageTable<CompanyKnowledgeVo> pageTable = new PageTable<>();

        if(companyAppDto == null || StringUtils.isEmpty(companyAppDto.getId())) {
            result.setSuccess(false);
            result.setErrorCode("参数为空");
            return result;
        }
        try {
            // 执行查询业务操作
            pageList = appSearchService.companyKnowledge(companyAppDto);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            result.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            result.setSuccess(false);
        }

        pageTable.setPageData(pageList);
        result.setData(pageTable);
        return result;
    }


    @ApiOperation(value = "企业成长性", notes = "企业成长性")
    @RequestMapping(value = "/companyGrowth", method = RequestMethod.POST)
    @ResponseBody
    public OperateResult<CompanyGrowthVo> companyGrowth(@RequestBody CompanyAppDto companyAppDto) {

        OperateResult<CompanyGrowthVo> operateResult = new OperateResult<>();
        if(companyAppDto == null || StringUtils.isEmpty(companyAppDto.getId()) || StringUtils.isEmpty(companyAppDto.getYear())){
            operateResult.setSuccess(false);
            operateResult.setErrorCode("参数为空");
            return operateResult;
        }

        try {
            // 执行查询业务操作
            CompanyGrowthVo companyGrowthVo = appSearchService.companyGrowth(companyAppDto);
            operateResult.setData(companyGrowthVo);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }


    @ApiOperation(value = "查询企业下应用信息", notes = "查询企业下应用信息")
    @RequestMapping(value = "/queryCompanyAppList", method = RequestMethod.POST)
    @ResponseBody
    public OperateResult<List<CompanyAppsVo>> queryCompanyAppList(@RequestBody CompanyAppDto companyAppDto) {
        OperateResult<List<CompanyAppsVo>> operateResult = new OperateResult<>();
        if(companyAppDto == null || StringUtils.isEmpty(companyAppDto.getId())){
            operateResult.setSuccess(false);
            operateResult.setErrorCode("参数为空");
            return operateResult;
        }
        try {
            // 执行查询业务操作
            List<CompanyAppsVo> companyAppVo = appSearchService.queryCompanyAppList(companyAppDto);
            operateResult.setData(companyAppVo);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            operateResult.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            operateResult.setSuccess(false);
        }
        return operateResult;
    }

}
