package cn.ijiami.appcha.service;

import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.common.dto.ChannelCoverRateDto;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.service.IEsBaseService;
import cn.zyn.framework.web.page.PageList;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author moxiaoning
 * @date 2025/2/25
 * @description$
 */
public interface IAppLifeIndexService extends IEsBaseService<EsAppLifeIndex> {

    /**
     * 获取本公司相关的应用集合
     *
     * @param companyDetailDto
     * @return java.util.List<cn.ijiami.appcha.entity.statistics.EsAppLifeIndex>
     * @author mxn
     * @date 10:23 2025/2/27
     **/
    List<EsAppLifeIndex> getSelfAppList(CompanyDetailDto companyDetailDto) throws ServiceException;

    /**
     * 获取本公司相关的应用集合(分页)
     *
     * @param companyDetailDto
     * @return cn.zyn.framework.web.page.PageList<cn.ijiami.appcha.entity.statistics.EsAppLifeIndex>
     * @author mxn
     * @date 11:52 2025/3/2
     **/
    PageList<EsAppLifeIndex> getSelfAppPageList(CompanyDetailDto companyDetailDto) throws ServiceException;


    /**
     * 获取同行业的应用集合
     *
     * @param companyDetailDto
     * @return java.util.List<cn.ijiami.appcha.entity.statistics.EsAppLifeIndex>
     * @author mxn
     * @date 10:24 2025/2/27
     **/
    List<EsAppLifeIndex> getSameIndutrysAppList(CompanyDetailDto companyDetailDto) throws ServiceException;

    /**
     * 根据资产寿命计算行业均值
     * 
     * @param appType app类型
     * @param industrySecondId app所属行业
     * @param fieldKey 求均值字段
     * @return
     * @throws IOException
     */
    BigDecimal countAvgByField(String appType, String industrySecondId, String fieldKey) throws IOException;

    /**
     * 例如求资产寿命排名
     * 1、先筛选行业+app类型
     * 2、统计number_assets_lifetime字段比targetValue大的数量
     * 3、+1得到排名
     * 
     * @param appType
     * @param industrySecondId
     * @param fieldKey 对比的参数 key
     * @param targetValue 对比值
     * @param publishKey
     * @param publishTime
     * @return
     * @throws IOException
     */
    int calculateRank(String appType, String industrySecondId, String fieldKey, Double targetValue,String publishKey, String publishTime) throws IOException;

    /**
     * 获取行业总数
     * 
     * @param appType
     * @param industrySecondId
     * @param fieldKey
     * @return
     * @throws IOException
     */
    int calculateTotal(String appType, String industrySecondId,String fieldKey) throws IOException;

    /**
     * 基于ids查询EsAppLifeIndex
     */
    PageList getAppLifeIndexList(ChannelCoverRateDto channelCoverRateDto) throws ServiceException;

    /**
     * 根据id查询
     * @param id
     * @return
     * @throws ServiceException
     */
    EsAppLifeIndex findById(String id);


    /**
     * 获取本公司相关的应用集合(排序分页)
     *
     * @param companyDetailDto
     * @return cn.zyn.framework.web.page.PageList<cn.ijiami.appcha.entity.statistics.EsAppLifeIndex>
     * @author mxn
     * @date 11:52 2025/3/2
     **/
    PageList<EsAppLifeIndex> getSelfAppSortPageList(CompanyDetailDto companyDetailDto) throws ServiceException;

}
