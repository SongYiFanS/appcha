package cn.ijiami.job.mapper;

import cn.ijiami.job.entity.doris.CompanyDownloadMonthDetail;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * @author syf
 * @date 2025-5-12 14:37
 */
@Mapper
@DS("doris")
public interface CompanyDownloadMonthDetailMapper extends BaseMapper<CompanyDownloadMonthDetail> {

    @Select("SELECT SUM(total_download_count) " +
            "FROM zy_masp_company_download_month_detail " +
            "WHERE id = #{companyId} AND `year` = #{year} AND `month` = #{month}")
    Long queryCompanyDownload(@Param("companyId") String companyId,
                              @Param("year") Integer year,
                              @Param("month") Integer month);

    @Select("SELECT IFNULL(SUM(total_download_count), 0) " +
            "FROM zy_masp_company_download_month_detail " +
            "WHERE industry_id = #{industryId} AND `year` = #{year} AND `month` = #{month}")
    Long queryIndustryDownload(@Param("industryId") String industryId,
                               @Param("year") Integer year,
                               @Param("month") Integer month);

    @Select("SELECT MAX(total_download_count) AS `maxValue`, MIN(total_download_count) AS `minValue` " +
            "FROM zy_masp_company_download_month_detail " +
            "WHERE industry_id = #{industryId} and `year` = #{year} and `month` =  #{month} ")
    Map<String, Long> findMaxAndMinByIndustryId(@Param("industryId") String industryId,
                                                @Param("year") Integer year, @Param("month") Integer month);


}
