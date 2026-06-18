package cn.ijiami.appcha.rest.section;

import cn.ijiami.appcha.service.section.SectionService;
import cn.ijiami.common.dto.section.SectionCompanyDto;
import cn.ijiami.common.dto.section.SectionRankingDto;
import cn.ijiami.common.search.CompanyDetail;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.zyn.framework.web.domain.PageListResult;
import cn.zyn.framework.web.domain.PageTable;
import cn.zyn.framework.web.page.PageList;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author syf
 * @date 2025-12-11 11:02
 */

@Api(tags = {"热门板块接口"})
@RestController
@RequestMapping("/section")
public class SectionController {

    private static final Logger logger = LoggerFactory.getLogger(SectionController.class);

    @Autowired
    private SectionService sectionService;


    @ApiOperation(value = "热门板块榜单列表-分页", notes = "热门板块榜单列表-分页")
    @PostMapping("/rankingList")
    public BaseResponse<Map<String, Object>> rankingList(@RequestBody SectionRankingDto sectionRankingDto){
        return BaseResponse.SUCCESS(sectionService.rankingList(sectionRankingDto));
    }

    @ApiOperation(value = "热门板块企业列表-分页", notes = "热门板块企业列表-分页")
    @PostMapping("/companyList")
    @ResponseBody
    public PageListResult<CompanyDetail> companyList(@RequestBody SectionCompanyDto sectionCompanyDto){
        PageList<CompanyDetail> pageList = new PageList<>();
        PageListResult<CompanyDetail> result = new PageListResult<>();
        PageTable<CompanyDetail> pageTable = new PageTable<>();

        if(sectionCompanyDto == null ||sectionCompanyDto.getId() ==null){
            result.setSuccess(false);
            result.setErrorMsg("参数异常");
            pageTable.setPageData(pageList);
            result.setData(pageTable);
            return result;
        }
        try {
            pageList = sectionService.companyList(sectionCompanyDto);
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

}
