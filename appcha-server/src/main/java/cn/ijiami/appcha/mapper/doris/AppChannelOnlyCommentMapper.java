package cn.ijiami.appcha.mapper.doris;

import cn.ijiami.appcha.entity.doris.AppChannelOnlyComment;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author syf
 * @date 2025-6-3 16:37
 */
@Mapper
@DS("doris")
public interface AppChannelOnlyCommentMapper extends BaseMapper<AppChannelOnlyComment> {

    @Select({
            "<script>",
            "SELECT IFNULL(AVG(CAST(total_comment_score_standard AS DOUBLE)), 0) ",
            "FROM zy_masp_channel_comment_app ",
            "WHERE armp_app_id = #{armpAppId} ",
            "AND channel_id IN ",
            "<foreach collection='channelIdList' item='id' open='(' separator=',' close=')'>",
            "#{id}",
            "</foreach>",
            "</script>"
    })
    Double getAvgCommentScore(@Param("armpAppId") String armpAppId,
                          @Param("channelIdList") List<String> channelIdList);

}
