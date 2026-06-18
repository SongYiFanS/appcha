package cn.ijiami.appcha.mapper.doris;

import cn.ijiami.appcha.entity.doris.AppDownloadMonthDetail;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

/**
 * @author syf
 * @date 2025-5-28 15:59
 */

@DS("doris")
@Mapper
public interface AppDownloadMonthDetailMapper extends BaseMapper<AppDownloadMonthDetail> {

    @Select("SELECT MAX(total_download_count) AS `maxValue`, MIN(total_download_count) AS `minValue` " +
            "FROM zy_masp_app_download_month_detail " +
            "WHERE industry_id = #{industryId} and `year` = #{year} and `month` =  #{month} ")
    Map<String, Long> findMaxAndMinByIndustryId(@Param("industryId") String industryId,
                                            @Param("year") Integer year, @Param("month") Integer month);

    @Select("SELECT IFNULL(SUM(total_download_count), 0) " +
            "FROM zy_masp_app_download_month_detail " +
            "WHERE industry_id = #{industryId} AND `year` = #{year} AND `month` = #{month}")
    Long getIndustryDownload(@Param("industryId") String industryId,
                             @Param("year") Integer year,
                             @Param("month") Integer month);

}
