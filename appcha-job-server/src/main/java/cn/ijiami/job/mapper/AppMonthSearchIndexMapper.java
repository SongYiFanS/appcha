package cn.ijiami.job.mapper;

import cn.ijiami.job.entity.doris.AppMonthSearchIndex;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author dzy
 */
@Mapper
@DS("doris")
public interface AppMonthSearchIndexMapper  extends BaseMapper<AppMonthSearchIndex> {

	@Select("SELECT MAX(value) AS maxV, MIN(value) AS minV " +
            "FROM zy_masp_month_app " +
            "WHERE `year` = #{year} and `month` =  #{month} ")
    Map<String, Long> findMaxAndMinByDate(@Param("year") Integer year, @Param("month") Integer month);


    @Select("SELECT * " +
            "FROM zy_masp_month_app " +
            "WHERE armp_app_id = #{armpAppId} " +
            "  AND platform_type = #{platformType} " +
            "  AND (year * 100 + month) >= " +
            "      CAST(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 6 MONTH), '%Y%m') AS INT) " +
            "ORDER BY year DESC, month DESC " +
            "LIMIT 1")
    AppMonthSearchIndex selectLatestHalfYear(@Param("armpAppId") String armpAppId,
                                                 @Param("platformType") Integer platformType);

}
