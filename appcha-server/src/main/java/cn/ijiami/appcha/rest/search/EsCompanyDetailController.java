package cn.ijiami.appcha.rest.search;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletResponse;

import cn.ijiami.appcha.service.IAppSearchService;
import cn.ijiami.common.enums.ExportTypeEnum;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;

import cn.ijiami.appcha.service.IEsCompanyDetailService;
import cn.ijiami.common.dto.CompanyAppDto;
import cn.ijiami.common.vo.CompanyInnovateChartVO;
import cn.ijiami.common.vo.CompanyInnovateListVO;
import cn.zyn.framework.web.domain.OperateResult;
import cn.zyn.framework.web.domain.PageListResult;
import cn.zyn.framework.web.domain.PageTable;
import cn.zyn.framework.web.page.PageList;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@RestController
@RequestMapping("/es/appsearch")
@Api(value = "/es/appsearch", tags = "企业详情")
public class EsCompanyDetailController {

    private static final Logger logger = LoggerFactory.getLogger(EsCompanyDetailController.class);

    @Autowired
    private IEsCompanyDetailService esCompanyDetailService;
    @Autowired
    private IAppSearchService appSearchService;


    @ApiOperation(value = "企业详情-企业创新力-行业布局-图表", notes = "企业详情-企业创新力-图表")
    @RequestMapping(value = "/company-innovate-industry-chart", method = RequestMethod.POST)
    @ResponseBody
    public OperateResult<List<CompanyInnovateChartVO>> companyInnovateIndustryChart(@RequestBody CompanyAppDto companyAppDto) {

    	OperateResult<List<CompanyInnovateChartVO>> result = new OperateResult<>();

        if(companyAppDto == null || StringUtils.isEmpty(companyAppDto.getId()) ){
            result.setSuccess(false);
            result.setErrorCode("参数为空");
            return result;
        }
        List<CompanyInnovateChartVO> industryLayoutChart = null;
        try {
            // 执行查询业务操作
            industryLayoutChart = esCompanyDetailService.companyInnovateIndustryChart(companyAppDto);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            result.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            result.setSuccess(false);
        }

        result.setData(industryLayoutChart);
        return result;
    }
    
    
    @ApiOperation(value = "企业详情-企业创新力-行业布局-分页列表", notes = "企业详情-企业创新力-分页列表")
    @RequestMapping(value = "/company-innovate-industry-pagelist", method = RequestMethod.POST)
    @ResponseBody
    public PageListResult<CompanyInnovateListVO> companyInnovateIndustryPagelist(@RequestBody CompanyAppDto companyAppDto) {

        PageList<CompanyInnovateListVO> pageList = new PageList<>();
        PageListResult<CompanyInnovateListVO> result = new PageListResult<>();
        PageTable<CompanyInnovateListVO> pageTable = new PageTable<>();

        if(companyAppDto == null || StringUtils.isEmpty(companyAppDto.getId())){
            result.setSuccess(false);
            result.setErrorCode("参数为空");
            return result;
        }

        try {
            // 执行查询业务操作
            pageList = esCompanyDetailService.companyInnovateIndustryPagelist(companyAppDto);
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
    
    
    @ApiOperation(value = "企业详情-列表导出", notes = "企业详情-列表导出")
    @GetMapping(value = "/company-export")
    public void companyExport(@RequestBody CompanyAppDto companyAppDto , HttpServletResponse response) {
        try {
            // 执行查询业务操作
        	companyAppDto.setPage(1);
        	companyAppDto.setRows(10000);
            PageList pageList = new PageList();
            List<String> includeColumnFiledNames = new ArrayList<>();
        	if(companyAppDto.getExportType() == ExportTypeEnum.DOWNSIDERISK.getValue()){
                pageList = appSearchService.companyDownsideRiskList(companyAppDto);
                includeColumnFiledNames.add("publishTime");
                includeColumnFiledNames.add("appName");
                includeColumnFiledNames.add("dataSource");
                includeColumnFiledNames.add("content");
            }else if(companyAppDto.getExportType() == ExportTypeEnum.BULLETINRISK.getValue()){
        	    pageList = appSearchService.companyBulletinList(companyAppDto);
                includeColumnFiledNames.add("bulletinTime");
                includeColumnFiledNames.add("appName");
                includeColumnFiledNames.add("organize");
                includeColumnFiledNames.add("problem");
            }else if(companyAppDto.getExportType() == ExportTypeEnum.BUSINESSRISK.getValue()){
        	    pageList = appSearchService.businessRiskList(companyAppDto);
                includeColumnFiledNames.add("dateTime");
                includeColumnFiledNames.add("latestVersion");
                includeColumnFiledNames.add("firstPublishTime");
                includeColumnFiledNames.add("latestPublishTime");
                includeColumnFiledNames.add("namePath");
                includeColumnFiledNames.add("statusName");
            }else if(companyAppDto.getExportType() == ExportTypeEnum.INDUSTRYLAYOUT.getValue()){
        	    pageList = esCompanyDetailService.companyInnovateIndustryPagelist(companyAppDto);
                includeColumnFiledNames.add("dateTime");
                includeColumnFiledNames.add("appName");
                includeColumnFiledNames.add("industryAnalysisResult");
            }else if(companyAppDto.getExportType() == ExportTypeEnum.FUNCTIONLAYOUT.getValue()){

            }else if(companyAppDto.getExportType() == ExportTypeEnum.COMPANYAPPCHANGE.getValue()){
        	    pageList = appSearchService.companyAppChange(companyAppDto);
            }else if(companyAppDto.getExportType() == ExportTypeEnum.COMPANYKNOWLEDGE.getValue()){
        	    pageList = appSearchService.companyKnowledge(companyAppDto);
                includeColumnFiledNames.add("name");
                includeColumnFiledNames.add("certOrganize");
                includeColumnFiledNames.add("firstPublishTime");
                includeColumnFiledNames.add("detail");
            }
            String fileName = URLEncoder.encode(ExportTypeEnum.getEnumName(companyAppDto.getExportType()), "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            
            EasyExcel.write(response.getOutputStream(), CompanyInnovateListVO.class)
            .excelType(ExcelTypeEnum.XLSX)
            .useDefaultStyle(false) // 不使用默认风格
            .includeColumnFieldNames(includeColumnFiledNames)
            .sheet(ExportTypeEnum.getEnumName(companyAppDto.getExportType())) // Sheet 自定义名称
            .doWrite(pageList.getList()); // 写入的数据
        } catch (Exception e) {
            logger.error("Exception", e);
        }
    }
    
    
    
    @ApiOperation(value = "企业详情-企业创新力-功能布局-图表", notes = "企业详情-企业创新力-功能布局-图表")
    @RequestMapping(value = "/company-innovate-function-chart", method = RequestMethod.POST)
    @ResponseBody
    public OperateResult<List<CompanyInnovateChartVO>> companyInnovateFunctionChart(@RequestBody CompanyAppDto companyAppDto) {

    	OperateResult<List<CompanyInnovateChartVO>> result = new OperateResult<>();

        if(companyAppDto == null || StringUtils.isEmpty(companyAppDto.getId()) ){
            result.setSuccess(false);
            result.setErrorCode("参数为空");
            return result;
        }
        List<CompanyInnovateChartVO> industryLayoutChart = null;
        try {
            // 执行查询业务操作
            industryLayoutChart = esCompanyDetailService.companyInnovateFunctionChart(companyAppDto);
        } catch (Exception e) {
            logger.error("Exception", e);
            // 记录失败的原因
            result.setErrorMsg("error msg");
            // 把操作的数据添加进入失败的集合中
            result.setSuccess(false);
        }

        result.setData(industryLayoutChart);
        return result;
    }
}
