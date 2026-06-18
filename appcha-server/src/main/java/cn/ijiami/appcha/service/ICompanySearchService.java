package cn.ijiami.appcha.service;

import cn.ijiami.appcha.entity.EsCompanyInfo;
import cn.ijiami.common.dto.AppSearchDto;
import cn.ijiami.common.search.CompanyDetail;
import cn.ijiami.common.vo.CompanySearchCriteriaVo;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.service.IEsBaseService;
import cn.zyn.framework.web.page.PageArgument;
import cn.zyn.framework.web.page.PageList;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;

import java.util.List;
import java.util.Map;

/**
 * 企业查询
 */
public interface ICompanySearchService extends IEsBaseService<EsCompanyInfo> {

    /**
     * 高亮分页查询
     * @param sourceBuilder
     * @return
     * @throws Exception
     */
    PageList<CompanyDetail> query(SearchSourceBuilder sourceBuilder, AppSearchDto appSearchDto) throws Exception;


    /**
     * 企业搜索条件
     * @return
     */
    Map<String, List<CompanySearchCriteriaVo>> companySearchCriteria();

    /**
     * 分页查询对象列表
     *
     * @param searchQuery  查询条件对象
     * @param pageArgument 分页参数对象
     * @param flag
     * @return PageList<CompanyInfo> 分页查询结果对象
     * @throws ServiceException
     */
    PageList<CompanyDetail> pageQueryEsCompanyInfo(NativeSearchQuery searchQuery, PageArgument pageArgument) throws Exception;

    /**
     * 通过企业id查询企业基本信息
     * @param companyId
     * @return
     * @throws Exception
     */
    CompanyDetail findCompanyInfo(String companyId) throws Exception;


    /**
     * 通过企业ID 批量查询企业想起
     * @param companyIds
     * @return
     */
    List<EsCompanyInfo> findCompanyInfoByCompanyIds(List<String> companyIds);
}
