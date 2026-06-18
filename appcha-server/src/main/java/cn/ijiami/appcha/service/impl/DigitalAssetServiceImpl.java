package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.EsCompanyAlias;
import cn.ijiami.appcha.entity.EsCompanyInfo;
import cn.ijiami.appcha.entity.EsSdkAgg;
import cn.ijiami.appcha.entity.armp.AiServerRecord;
import cn.ijiami.appcha.entity.armp.AiServerRegister;
import cn.ijiami.appcha.entity.armp.AlgorithmInfo;
import cn.ijiami.appcha.entity.armp.MCPInfo;
import cn.ijiami.appcha.mapper.armp.AiServerRecordMapper;
import cn.ijiami.appcha.mapper.armp.AiServerRegisterMapper;
import cn.ijiami.appcha.mapper.armp.AlgorithmInfoMapper;
import cn.ijiami.appcha.mapper.armp.MCPInfoMapper;
import cn.ijiami.appcha.service.IDigitalAssetService;
import cn.ijiami.appcha.util.DateUtils;
import cn.ijiami.appcha.util.NumberFormatUtil;
import cn.ijiami.common.dto.DigitalAssetDto;
import cn.ijiami.common.enums.DigitalAssetTypeEnum;
import cn.ijiami.common.enums.SdkFunctionTypeEnum;
import cn.ijiami.common.vo.CompanyAppVo;
import cn.ijiami.common.vo.DigitalAssetCountVo;
import cn.zyn.framework.web.domain.PageListResult;
import cn.zyn.framework.web.domain.PageTable;
import cn.zyn.framework.web.page.PageList;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DigitalAssetServiceImpl implements IDigitalAssetService {

    @Resource
    ElasticsearchRestTemplate elasticsearchRestTemplate;
    @Resource
    AlgorithmInfoMapper algorithmInfoMapper;
    @Resource
    AiServerRegisterMapper aiServerRegisterMapper;
    @Resource
    AiServerRecordMapper aiServerRecordMapper;
    @Resource
    MCPInfoMapper mcpInfoMapper;


    /**
     * 查询SDK资产（ES查询实现）
     */
    private PageListResult<CompanyAppVo> querySdk(DigitalAssetDto digitalAssetDto, List<String> nameList) {
        log.info("执行SDK资产查询（ES查询）");

        // 构建分页参数
        int pageNum = digitalAssetDto.getPage();
        int pageSize = digitalAssetDto.getRows();

        // 构建布尔查询条件
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        
        // 查询 company_list.id 包含企业ID的记录
        // 使用 nested query 来匹配 company_list 中的 id
        boolQueryBuilder.must(QueryBuilders.nestedQuery("company_list",
                QueryBuilders.termQuery("company_list.id.keyword", digitalAssetDto.getCompanyId()),
                ScoreMode.None));

        // 构建 NativeSearchQuery
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withPageable(org.springframework.data.domain.PageRequest.of(pageNum - 1, pageSize))
                .withSort(SortBuilders.fieldSort("modify_time").order(SortOrder.DESC))
                .build();

        // 执行查询
        SearchHits<EsSdkAgg> searchHits = elasticsearchRestTemplate.search(searchQuery, EsSdkAgg.class);

        // 转换为VO列表
        List<CompanyAppVo> voList = new ArrayList<>();
        if (searchHits.hasSearchHits()) {
            voList = searchHits.getSearchHits().stream()
                    .map(hit -> convertSdkAggToVo(hit.getContent()))
                    .collect(Collectors.toList());
        }

        // 获取总数
        long total = searchHits.getTotalHits();

        // 构建分页对象
        PageList<CompanyAppVo> pageList = new PageList<>();
        pageList.setList(voList);
        pageList.setTotal(total);
        pageList.setPageNum(pageNum);
        pageList.setPageSize(pageSize);

        // 构建返回结果
        PageTable<CompanyAppVo> pageTable = new PageTable<>();
        pageTable.setPageData(pageList);
        pageTable.setTotalCount(total);

        PageListResult<CompanyAppVo> result = new PageListResult<>();
        result.setData(pageTable);

        return result;
    }

    @Override
    public PageListResult<CompanyAppVo> pageList(DigitalAssetDto digitalAssetDto) {
        //查询公司信息
        EsCompanyInfo esCompanyInfo = findEsCompanyById(digitalAssetDto.getCompanyId());
        if (esCompanyInfo == null) {
            log.warn("未找到公司信息，companyId: {}", digitalAssetDto.getCompanyId());
            return new PageListResult<>();
        }

        List<String> nameList = new ArrayList<>();
        List<EsCompanyAlias> esCompanyAliasList = esCompanyInfo.getUsedName();
        if (!CollectionUtils.isEmpty(esCompanyAliasList)) {
            nameList = esCompanyAliasList.stream()
                    .map(EsCompanyAlias::getName)
                    .collect(Collectors.toList());
        }
        nameList.add(esCompanyInfo.getName());

        // 根据数字资产类型执行不同的查询策略
        Integer assetType = digitalAssetDto.getDigitalAssetType();
        if (assetType == null) {
            log.warn("数字资产类型为空，默认查询算法类型");
            assetType = 1;
        }

        switch (assetType) {
            case 5:
                // 算法
                return queryAlgorithm(digitalAssetDto, nameList);
            case 6:
                // 大模型
                return queryLargeModel(digitalAssetDto, nameList);
            case 7:
                // MCP
                return queryMcp(digitalAssetDto, nameList);
            case 8:
                // SDK
                return querySdk(digitalAssetDto, nameList);
            default:
                log.warn("不支持的数字资产类型: {}", assetType);
                return new PageListResult<>();
        }
    }

    /**
     * 查询算法资产
     */
    private PageListResult<CompanyAppVo> queryAlgorithm(DigitalAssetDto digitalAssetDto, List<String> nameList) {
        log.info("执行算法资产查询");

        // 构建分页查询
        Page<AlgorithmInfo> page = new Page<>(digitalAssetDto.getPage(), digitalAssetDto.getRows());

        // 构建查询条件
        QueryWrapper<AlgorithmInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("algorithm_company", nameList);
        queryWrapper.orderByDesc("algorithm_publish_date");

        // 执行分页查询
        Page<AlgorithmInfo> algorithmPage = algorithmInfoMapper.selectPage(page, queryWrapper);

        // 转换为VO
        List<CompanyAppVo> voList = algorithmPage.getRecords().stream()
                .map(this::convertAlgorithmToVo)
                .collect(Collectors.toList());

        // 构建返回结果
        return buildPageResult(voList, algorithmPage);
    }

    /**
     * 查询大模型资产（内存分页实现）
     */
    private PageListResult<CompanyAppVo> queryLargeModel(DigitalAssetDto digitalAssetDto, List<String> nameList) {
        log.info("执行大模型资产查询（内存分页）");

        // 查询所有备案记录
        QueryWrapper<AiServerRecord> recordQueryWrapper = new QueryWrapper<>();
        recordQueryWrapper.in("record_company", nameList);
        recordQueryWrapper.orderByDesc("record_time");
        List<AiServerRecord> allRecords = aiServerRecordMapper.selectList(recordQueryWrapper);

        // 查询所有登记记录
        QueryWrapper<AiServerRegister> registerQueryWrapper = new QueryWrapper<>();
        registerQueryWrapper.in("register_company", nameList);
        registerQueryWrapper.orderByDesc("register_time");
        List<AiServerRegister> allRegisters = aiServerRegisterMapper.selectList(registerQueryWrapper);

        // 合并并转换为VO列表
        List<CompanyAppVo> allVoList = new ArrayList<>();

        // 转换备案记录
        if (!CollectionUtils.isEmpty(allRecords)) {
            List<CompanyAppVo> recordVoList = allRecords.stream()
                    .map(this::convertLargeModelToVo)
                    .collect(Collectors.toList());
            allVoList.addAll(recordVoList);
        }

        // 转换登记记录
        if (!CollectionUtils.isEmpty(allRegisters)) {
            List<CompanyAppVo> registerVoList = allRegisters.stream()
                    .map(this::convertRegisterToVo)
                    .collect(Collectors.toList());
            allVoList.addAll(registerVoList);
        }

        // 按更新时间降序排序
        allVoList.sort((v1, v2) -> {
            if (v1.getUpdateTime() == null && v2.getUpdateTime() == null) return 0;
            if (v1.getUpdateTime() == null) return 1;
            if (v2.getUpdateTime() == null) return -1;
            return v2.getUpdateTime().compareTo(v1.getUpdateTime());
        });

        // 内存分页
        int total = allVoList.size();
        int pageNum = digitalAssetDto.getPage();
        int pageSize = digitalAssetDto.getRows();
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);

        List<CompanyAppVo> pageVoList;
        if (fromIndex >= total) {
            pageVoList = new ArrayList<>();
        } else {
            pageVoList = allVoList.subList(fromIndex, toIndex);
        }

        // 构建分页对象
        PageList<CompanyAppVo> pageList = new PageList<>();
        pageList.setList(pageVoList);
        pageList.setTotal((long) total);
        pageList.setPageNum(pageNum);
        pageList.setPageSize(pageSize);

        // 构建返回结果
        PageTable<CompanyAppVo> pageTable = new PageTable<>();
        pageTable.setPageData(pageList);
        pageTable.setTotalCount((long) total);

        PageListResult<CompanyAppVo> result = new PageListResult<>();
        result.setData(pageTable);

        return result;
    }

    /**
     * 查询MCP资产
     */
    private PageListResult<CompanyAppVo> queryMcp(DigitalAssetDto digitalAssetDto, List<String> nameList) {
        log.info("执行MCP资产查询");

        // 构建分页查询
        Page<MCPInfo> page = new Page<>(digitalAssetDto.getPage(), digitalAssetDto.getRows());

        // 构建查询条件
        QueryWrapper<MCPInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("mcp_developer", nameList);
        queryWrapper.orderByDesc("mcp_publish_date");

        // 执行分页查询
        Page<MCPInfo> mcpPage = mcpInfoMapper.selectPage(page, queryWrapper);

        // 转换为VO
        List<CompanyAppVo> voList = mcpPage.getRecords().stream()
                .map(this::convertMcpInfoToVo)
                .collect(Collectors.toList());

        // 构建返回结果
        return buildPageResult(voList, mcpPage);
    }

    /**
     * 构建分页结果
     */
    private <T> PageListResult<CompanyAppVo> buildPageResult(List<CompanyAppVo> voList, Page<T> page) {
        // 构建分页对象
        PageList<CompanyAppVo> pageList = new PageList<>();
        pageList.setList(voList);
        pageList.setTotal(page.getTotal());
        pageList.setPageNum((int) page.getCurrent());
        pageList.setPageSize((int) page.getSize());

        // 构建返回结果
        PageTable<CompanyAppVo> pageTable = new PageTable<>();
        pageTable.setPageData(pageList);
        pageTable.setTotalCount(page.getTotal());

        PageListResult<CompanyAppVo> result = new PageListResult<>();
        result.setData(pageTable);
        return result;
    }


    /**
     * 将AlgorithmInfo转换为DigitalAssetResultVo
     */
    private CompanyAppVo convertAlgorithmToVo(AlgorithmInfo algorithmInfo) {
        CompanyAppVo vo = new CompanyAppVo();
        vo.setName(algorithmInfo.getAlgorithmName());
        vo.setCategory(algorithmInfo.getAlgorithmCategory());
        vo.setAppProduct(algorithmInfo.getApplicationProducts());
        vo.setRecordNumber(algorithmInfo.getAlgorithmRecordNumber());
        vo.setDescription(algorithmInfo.getAlgorithmDescription());
        vo.setDigitalAssetType(DigitalAssetTypeEnum.ALGORITHM.getValue()); // 算法类型
        return vo;
    }

    /**
     * 将AiServerRecord转换为DigitalAssetResultVo（大模型）
     */
    private CompanyAppVo convertLargeModelToVo(AiServerRecord record) {
        CompanyAppVo vo = new CompanyAppVo();
        vo.setName(record.getModelName());
        vo.setDevelopmentMode("自研");
        vo.setLocation(record.getDependency());
        vo.setRecordNumber(record.getRecordNumber());
        vo.setRecordTime(record.getRecordTime());
        vo.setDigitalAssetType(DigitalAssetTypeEnum.LARGE_MODEL.getValue()); // 大模型类型
        return vo;
    }

    /**
     * 将AiServerRegister转换为DigitalAssetResultVo（大模型）
     */
    private CompanyAppVo convertRegisterToVo(AiServerRegister register) {
        CompanyAppVo vo = new CompanyAppVo();
        vo.setName(register.getApplicationFunctionName());
        vo.setDevelopmentMode("引进");
        vo.setLocation(register.getDependency());
        vo.setRecordNumber(register.getRegisterNumber());
        vo.setRecordTime(register.getRegisterTime());
        vo.setDigitalAssetType(DigitalAssetTypeEnum.LARGE_MODEL.getValue()); // 大模型
        return vo;
    }

    /**
     * 将MCPInfo转换为DigitalAssetResultVo（MCP）
     */
    private CompanyAppVo convertMcpInfoToVo(MCPInfo mcpInfo) {
        CompanyAppVo vo = new CompanyAppVo();
        vo.setName(mcpInfo.getMcpName());
        vo.setCollectCount(NumberFormatUtil.formatNumber(mcpInfo.getMcpCollectNum()));
        vo.setOnlineTime(mcpInfo.getMcpPublishDate());
        vo.setCallCount(NumberFormatUtil.formatNumber(mcpInfo.getMcpUsedNum()));
        vo.setDescription(mcpInfo.getMcpDescription());
        vo.setDigitalAssetType(DigitalAssetTypeEnum.MCP.getValue()); // MCP类型
        return vo;
    }

    /**
     * 将EsSdkAgg转换为DigitalAssetResultVo（SDK）
     */
    private CompanyAppVo convertSdkAggToVo(EsSdkAgg sdkAgg) {
        CompanyAppVo vo = new CompanyAppVo();
        vo.setName(sdkAgg.getName());
        vo.setType(SdkFunctionTypeEnum.getDescByValue(sdkAgg.getFunctionType()));
        vo.setIsCharged(sdkAgg.getPayFlag()==1);
        vo.setLatestVersion(sdkAgg.getLastVersion());
        vo.setUpdateTime(DateUtils.stringToDate(sdkAgg.getModifyTime(),DateUtils.sdf5));
        vo.setDescription(sdkAgg.getDescription());
        vo.setDigitalAssetType(DigitalAssetTypeEnum.SDK.getValue()); // SDK类型
        return vo;
    }


    public EsCompanyInfo findEsCompanyById(String id) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", id));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsCompanyInfo> search = elasticsearchRestTemplate.search(searchQuery, EsCompanyInfo.class);
        if (search.hasSearchHits()) {
            return search.getSearchHits().get(0).getContent();
        }
        return null;
    }

    @Override
    public DigitalAssetCountVo countAssets(String companyId) {
        log.info("开始统计企业数字资产数量，companyId: {}", companyId);

        // 查询公司信息获取企业名称列表
        EsCompanyInfo esCompanyInfo = findEsCompanyById(companyId);
        if (esCompanyInfo == null) {
            log.warn("未找到公司信息，companyId: {}", companyId);
            return new DigitalAssetCountVo();
        }

        List<String> nameList = new ArrayList<>();
        List<EsCompanyAlias> esCompanyAliasList = esCompanyInfo.getUsedName();
        if (!CollectionUtils.isEmpty(esCompanyAliasList)) {
            nameList = esCompanyAliasList.stream()
                    .map(EsCompanyAlias::getName)
                    .collect(Collectors.toList());
        }
        nameList.add(esCompanyInfo.getName());

        DigitalAssetCountVo countVo = new DigitalAssetCountVo();

        // 统计算法数量
        long algorithmCount = countAlgorithm(nameList);
        countVo.setAlgorithmCount(algorithmCount);
        log.info("算法数量: {}", algorithmCount);

        // 统计大模型数量
        long largeModelCount = countLargeModel(nameList);
        countVo.setLargeModelCount(largeModelCount);
        log.info("大模型数量: {}", largeModelCount);

        // 统计MCP数量
        long mcpCount = countMcp(nameList);
        countVo.setMcpCount(mcpCount);
        log.info("MCP数量: {}", mcpCount);

        // 统计SDK数量
        long sdkCount = countSdk(companyId);
        countVo.setSdkCount(sdkCount);
        log.info("SDK数量: {}", sdkCount);


        return countVo;
    }

    /**
     * 统计算法数量
     */
    private long countAlgorithm(List<String> nameList) {
        try {
            QueryWrapper<AlgorithmInfo> queryWrapper = new QueryWrapper<>();
            queryWrapper.in("algorithm_company", nameList);
            return algorithmInfoMapper.selectCount(queryWrapper);
        } catch (Exception e) {
            log.error("统计算法数量异常", e);
            return 0L;
        }
    }

    /**
     * 统计大模型数量（备案 + 登记）
     */
    private long countLargeModel(List<String> nameList) {
        try {
            // 统计备案记录数量
            QueryWrapper<AiServerRecord> recordQueryWrapper = new QueryWrapper<>();
            recordQueryWrapper.in("record_company", nameList);
            long recordCount = aiServerRecordMapper.selectCount(recordQueryWrapper);

            // 统计登记记录数量
            QueryWrapper<AiServerRegister> registerQueryWrapper = new QueryWrapper<>();
            registerQueryWrapper.in("register_company", nameList);
            long registerCount = aiServerRegisterMapper.selectCount(registerQueryWrapper);

            return recordCount + registerCount;
        } catch (Exception e) {
            log.error("统计大模型数量异常", e);
            return 0L;
        }
    }

    /**
     * 统计MCP数量
     */
    private long countMcp(List<String> nameList) {
        try {
            QueryWrapper<MCPInfo> queryWrapper = new QueryWrapper<>();
            queryWrapper.in("mcp_developer", nameList);
            return mcpInfoMapper.selectCount(queryWrapper);
        } catch (Exception e) {
            log.error("统计MCP数量异常", e);
            return 0L;
        }
    }

    /**
     * 统计SDK数量（ES查询）
     */
    private long countSdk(String companyId) {
        try {
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            boolQueryBuilder.must(QueryBuilders.nestedQuery("company_list",
                    QueryBuilders.termQuery("company_list.id.keyword", companyId),
                    ScoreMode.None));

            NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                    .withQuery(boolQueryBuilder)
                    .build();

            SearchHits<EsSdkAgg> searchHits = elasticsearchRestTemplate.search(searchQuery, EsSdkAgg.class);
            return searchHits.getTotalHits();
        } catch (Exception e) {
            log.error("统计SDK数量异常", e);
            return 0L;
        }
    }


}
