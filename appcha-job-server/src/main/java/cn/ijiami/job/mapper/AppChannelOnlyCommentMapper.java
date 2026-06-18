package cn.ijiami.job.mapper;

import cn.ijiami.job.entity.doris.AppChannelOnlyComment;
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
public interface AppChannelOnlyCommentMapper extends BaseMapper<AppChannelOnlyComment>{

    @Select("SELECT AVG(CAST(total_comment_score_standard AS DOUBLE)) " +
            "FROM zy_masp_channel_comment_app " +
            "WHERE armp_app_id = #{appId} " +
            "AND `year` = #{year} " +
            "AND `month` = #{month} and total_comment_score_standard is not null ")
    Double getTotalCommentAvgScore(@Param("appId") String appId,
                                   @Param("year") Integer year,
                                   @Param("month") Integer month);

}
