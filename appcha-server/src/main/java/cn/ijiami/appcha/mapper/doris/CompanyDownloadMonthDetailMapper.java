package cn.ijiami.appcha.mapper.doris;

import cn.ijiami.appcha.entity.doris.CompanyDownloadMonthDetail;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author syf
 * @date 2025-6-9 16:43
 */
@DS("doris")
@Mapper
public interface CompanyDownloadMonthDetailMapper extends BaseMapper<CompanyDownloadMonthDetail> {

    @Select("SELECT IFNULL(SUM(total_download_count), 0) " +
            "FROM zy_masp_company_download_month_detail " +
            "WHERE industry_id = #{industryId} " +
            "AND `year` = #{year} " +
            "AND `month` = #{month}")
    Long getTotalDownloadCountSum(@Param("industryId") String industryId,
                               @Param("year") Integer year,
                               @Param("month") Integer month);

    @Select("SELECT IFNULL(AVG(total_download_count), 0) " +
            "FROM zy_masp_company_download_month_detail " +
            "WHERE industry_id = #{industryId} " +
            "AND `year` = #{year} " +
            "AND `month` = #{month}")
    Double getTotalDownloadCountAvg(@Param("industryId") String industryId,
                                  @Param("year") Integer year,
                                  @Param("month") Integer month);

    @Select("SELECT total_download_count " +
            "FROM zy_masp_company_download_month_detail " +
            "WHERE id = #{id} " +
            "AND `year` = #{year} " +
            "AND `month` = #{month}")
    Long getTotalDownloadCount(@Param("industryId") String id,
                               @Param("year") Integer year,
                               @Param("month") Integer month);

}
