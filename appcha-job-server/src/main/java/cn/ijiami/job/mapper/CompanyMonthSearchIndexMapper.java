package cn.ijiami.job.mapper;

import cn.ijiami.job.entity.doris.CompanyMonthSearchIndex;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author dzy
 */
@Mapper
@DS("doris")
public interface CompanyMonthSearchIndexMapper extends BaseMapper<CompanyMonthSearchIndex> {

    @Select("SELECT * " +
                    "FROM zy_masp_month_company " +
                    "WHERE armp_company_id = #{armpCompanyId} " +
                    "  AND platform_type = #{platformType} " +
                    "  AND (year * 100 + month) >= " +
                    "      CAST(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 6 MONTH), '%Y%m') AS INT) " +
                    "ORDER BY year DESC, month DESC " +
                    "LIMIT 1")
    CompanyMonthSearchIndex selectLatestHalfYear(@Param("armpCompanyId") String armpCompanyId,
                                                 @Param("platformType") Integer platformType);



}
