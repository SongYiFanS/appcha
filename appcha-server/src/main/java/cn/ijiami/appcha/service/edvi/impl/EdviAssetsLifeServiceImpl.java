package cn.ijiami.appcha.service.edvi.impl;

import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.appcha.service.IAppLifeIndexService;
import cn.ijiami.appcha.service.ICompanyLifeIndexService;
import cn.ijiami.appcha.service.edvi.IEdviAssetsLifeService;
import cn.ijiami.appcha.util.DateUtils;
import cn.ijiami.appcha.util.DoubleToBigDecimalUtil;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.vo.company.detail.assetslife.CompanyAssetsLifeResultVo;
import cn.ijiami.common.vo.company.detail.assetslife.CompanyAssetsLifeVo;
import cn.ijiami.appcha.constant.EsFieldConstant;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author moxiaoning
 * @date 2025/2/26
 * @description$
 */
@Service
public class EdviAssetsLifeServiceImpl implements IEdviAssetsLifeService {

    @Autowired
    private ICompanyLifeIndexService companyLifeIndexService;
    @Autowired
    private IAppLifeIndexService appLifeIndexService;
    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Override
    public CompanyAssetsLifeResultVo getAssetsLifeInfo(CompanyDetailDto companyDetailDto) throws Exception {
        //主企业信息
        EsCompanyLifeIndex esCompanyLifeIndex = new EsCompanyLifeIndex();
        esCompanyLifeIndex.setId(companyDetailDto.getCompanyInfoId());
        EsCompanyLifeIndex companyInfo = companyLifeIndexService.getById(esCompanyLifeIndex, EsCompanyLifeIndex.class);
        if (companyInfo == null) {
            return null;
        }
        //数字资产寿命
        CompanyAssetsLifeResultVo companyAssetsLifeResultVo = new CompanyAssetsLifeResultVo();
        //更新时间
        companyAssetsLifeResultVo.setDataUpdateTime(companyInfo.getModifyTime());
        //基础信息
        CompanyAssetsLifeVo baseInfo = new CompanyAssetsLifeVo();
        baseInfo.setCompanyName(companyInfo.getName());
        baseInfo.setAssetsLife(companyInfo.getNumberAssetsLifetime());
        companyAssetsLifeResultVo.setBaseInfo(baseInfo);
        if(Objects.nonNull(companyInfo.getEconomyIndustryInfo()) && StringUtils.isNotEmpty(companyInfo.getEconomyIndustryInfo().getIndustrySecondId())) {
            //同行业企业集合
            BoolQueryBuilder companyBoolQueryBuilder = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, companyInfo.getEconomyIndustryInfo().getIndustrySecondId()));
            NativeSearchQuery searchLifeTop3Query = new NativeSearchQueryBuilder()
                    .withQuery(companyBoolQueryBuilder)
                    .withSorts(SortBuilders.fieldSort("number_assets_lifetime").order(SortOrder.DESC))
                    .withSorts(SortBuilders.fieldSort("register_time").order(SortOrder.ASC))
                    .build();
            //第一页前3条
            Pageable page = PageRequest.of(0, 3);
            searchLifeTop3Query.setPageable(page);
            List<EsCompanyLifeIndex> companyInfoListTop3 = companyLifeIndexService.queryForListData(searchLifeTop3Query, EsCompanyLifeIndex.class);

            List<CompanyAssetsLifeVo> resultListTop3 = new ArrayList<>();
            for (EsCompanyLifeIndex temp : companyInfoListTop3) {
                CompanyAssetsLifeVo vo = new CompanyAssetsLifeVo();
                vo.setCompanyName(temp.getName());
                vo.setAssetsLife(temp.getNumberAssetsLifetime());
                resultListTop3.add(vo);
            }
            companyAssetsLifeResultVo.setLeftTop3List(resultListTop3);
        }

        //同类型同行业的关联公司app集合
        List<EsAppLifeIndex> appInfoList = appLifeIndexService.getSelfAppList(companyDetailDto);
        if (CollectionUtils.isEmpty(appInfoList)) {
        	return companyAssetsLifeResultVo;
        }

        List<CompanyAssetsLifeVo> rightRankList = new ArrayList<>();

        for (EsAppLifeIndex esAppLifeIndex : appInfoList) {
        	String appType = String.valueOf(companyDetailDto.getAppTypeEnum().getValue());
        	String industrySecondId = null;
            CompanyAssetsLifeVo vo = new CompanyAssetsLifeVo();
        	if(null != esAppLifeIndex.getEconomyIndustryInfo()) {
        		industrySecondId = esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();
                //行业均值
                BigDecimal avgLifeTime = appLifeIndexService.countAvgByField(appType, industrySecondId, "number_assets_lifetime");
                vo.setIndustryAvgAssetsLife(avgLifeTime);

                //查询排名情况
                int rank = appLifeIndexService.calculateRank(appType, industrySecondId, "number_assets_lifetime", Double.valueOf(esAppLifeIndex.getNumberAssetsLifetime()),"first_publish_time",esAppLifeIndex.getFirstPublishTime());
                vo.setRank("排名第" + rank);
                vo.setIndustryName(esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondName());
        	}
            vo.setAssetsLife(esAppLifeIndex.getNumberAssetsLifetime());
            vo.setAssetsName(esAppLifeIndex.getName());
            vo.setSuspectedToBe(esAppLifeIndex.getSuspectedToBe());
            rightRankList.add(vo);
        }
        companyAssetsLifeResultVo.setRightRankList(rightRankList);
        return companyAssetsLifeResultVo;
    }
}
