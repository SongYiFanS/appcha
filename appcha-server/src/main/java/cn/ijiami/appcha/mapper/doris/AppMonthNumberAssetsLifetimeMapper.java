package cn.ijiami.appcha.mapper.doris;

import cn.ijiami.appcha.entity.doris.AppMonthNumberAssetsLifetime;
import cn.ijiami.common.vo.company.detail.chart.CompetitivenessVo;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author syf
 * @date 2025-11-13 10:42
 */

@Mapper
@DS("doris")
public interface AppMonthNumberAssetsLifetimeMapper extends BaseMapper<AppMonthNumberAssetsLifetime> {


    @Select("<script>" +
            "SELECT MAX(number_assets_lifetime) AS industryMax, AVG(number_assets_lifetime) AS industryAvg, `month` " +
            "FROM zy_masp_app_month_number_assets_lifetime " +
            "WHERE industry_id = #{industryId} AND `year` = #{year} " +
            "AND `month` IN " +
            "<foreach collection='months' item='month' open='(' separator=',' close=')'>" +
            "   #{month}" +
            "</foreach>" +
            " GROUP BY `year`, `month`" +
            "</script>")
    List<CompetitivenessVo> findMaxAndMinByIndustryId(@Param("industryId") String industryId,
                                                      @Param("year") Integer year, @Param("months") List<Integer> months);


    @Select("<script>" +
            "SELECT COUNT(*) " +
            "FROM zy_masp_app_month_number_assets_lifetime " +
            "WHERE industry_id = #{industryId} " +
            "AND year = #{year} " +
            "AND month = #{month} " +
            "AND number_assets_lifetime > #{numberAssetsLifetime} " +
            "AND (app_type = #{appType} OR app_type IS NULL) " +
            "</script>")
    Long getNumberAssetLifetimeRanking(
            @Param("numberAssetsLifetime") BigDecimal numberAssetsLifetime,
            @Param("industryId") String industryId,
            @Param("year") Integer year,
            @Param("month") Integer month,
            @Param("appType") String appType
    );

}
