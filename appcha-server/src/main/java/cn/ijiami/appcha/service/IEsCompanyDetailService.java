package cn.ijiami.appcha.service;

import java.util.List;

import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;

import cn.ijiami.appcha.entity.EsAppInfo;
import cn.ijiami.appcha.entity.IndustryEntity;
import cn.ijiami.common.dto.CompanyAppDto;
import cn.ijiami.common.vo.CompanyInnovateChartVO;
import cn.ijiami.common.vo.CompanyInnovateListVO;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.service.IEsBaseService;
import cn.zyn.framework.web.page.PageArgument;
import cn.zyn.framework.web.page.PageList;

/**
 * app查询
 */
public interface IEsCompanyDetailService extends IEsBaseService<EsAppInfo>{

	/**
	 * 企业详情-企业创新力-行业布局-分页列表
	 * 
	 * @param companyAppDto
	 * @return
	 * @throws ServiceException
	 */
	PageList<CompanyInnovateListVO> companyInnovateIndustryPagelist(CompanyAppDto companyAppDto) throws ServiceException;

	/**
	 * 企业详情-企业创新力-行业布局-图表
	 * 
	 * @param companyAppDto
	 * @return
	 */
	List<CompanyInnovateChartVO> companyInnovateIndustryChart(CompanyAppDto companyAppDto);

	/**
	 * 企业详情-企业创新力-功能布局-图表
	 * 
	 * @param companyAppDto
	 * @return
	 */
	List<CompanyInnovateChartVO> companyInnovateFunctionChart(CompanyAppDto companyAppDto);
	
}
