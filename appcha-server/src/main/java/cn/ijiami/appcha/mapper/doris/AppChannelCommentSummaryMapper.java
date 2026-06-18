package cn.ijiami.appcha.mapper.doris;

import cn.ijiami.appcha.entity.doris.AppChannelCommentSummary;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author syf
 * @date 2025-6-3 16:37
 */
@Mapper
@DS("doris")
public interface AppChannelCommentSummaryMapper extends BaseMapper<AppChannelCommentSummary> {

    @Select("SELECT IFNULL(SUM(IFNULL(total_bad_comment, 0) + IFNULL(total_comment_number, 0)), 0) AS total_sum " +
            "FROM zy_masp_app_comment_summary " +
            "WHERE armp_app_id = #{armpAppId} ")
    Long getTotalCommentSum(@Param("armpAppId") String armpAppId);

}
