package cn.ijiami.appcha.service.section;

import cn.ijiami.common.dto.section.SectionCompanyDto;
import cn.ijiami.common.dto.section.SectionRankingDto;
import cn.ijiami.common.search.CompanyDetail;
import cn.zyn.framework.web.page.PageList;

import java.util.Map;

/**
 * @author syf
 * @date 2025-12-11 11:19
 */

public interface SectionService {

    /**
     * 热门板块榜单列表-分页
     * @return
     */
    Map<String, Object> rankingList(SectionRankingDto sectionRankingDto);

    /**
     * 热门板块企业列表-分页
     * @param sectionCompanyDto
     * @return
     */
    PageList<CompanyDetail> companyList(SectionCompanyDto sectionCompanyDto) throws Exception;
}
