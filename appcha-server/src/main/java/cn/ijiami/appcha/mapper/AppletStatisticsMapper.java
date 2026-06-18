package cn.ijiami.appcha.mapper;

import cn.ijiami.appcha.entity.AppletStatistics;
import cn.ijiami.common.vo.CategoryTypeVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author syf
 * @date 2026-2-25 14:41
 */
@Mapper
public interface AppletStatisticsMapper extends BaseMapper<AppletStatistics> {

    List<CategoryTypeVo> queryCategoryList(@Param("year") Integer year, @Param("month") Integer month, @Param("rankType") String rankType);

    List<CategoryTypeVo> queryOldCategoryList(@Param("year") Integer year, @Param("month") Integer month);


}
