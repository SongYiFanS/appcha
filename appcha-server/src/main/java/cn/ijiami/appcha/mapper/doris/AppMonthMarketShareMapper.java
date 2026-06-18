package cn.ijiami.appcha.mapper.doris;

import cn.ijiami.appcha.entity.doris.AppMonthMarketShare;
import cn.ijiami.common.vo.company.detail.chart.CompetitivenessVo;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author syf
 * @date 2025-5-14 16:17
 */
@Mapper
@DS("doris")
public interface AppMonthMarketShareMapper extends BaseMapper<AppMonthMarketShare> {

    @Select("<script>" +
            "SELECT MAX(market_share) AS industryMax, AVG(market_share) AS industryAvg, `month` " +
            "FROM zy_masp_app_month_market_share " +
            "WHERE industry_id = #{industryId} AND `year` = #{year} " +
            "AND `month` IN " +
            "<foreach collection='months' item='month' open='(' separator=',' close=')'>" +
            "   #{month}" +
            "</foreach>" +
            " GROUP BY `year`, `month`" +
            "</script>")
    List<CompetitivenessVo> findMaxAndMinByIndustryId(@Param("industryId") String industryId,
                                                      @Param("year") Integer year, @Param("months") List<Integer> months);

}
