package cn.ijiami.appcha.mapper.armp.section;

import cn.ijiami.appcha.entity.armp.section.SectionRanking;
import cn.ijiami.common.dto.section.SectionRankingDto;
import cn.ijiami.common.vo.section.SectionRankingVo;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author syf
 * @date 2025-10-30 14:45
 */

@Mapper
@DS("armpmysql")
public interface SectionRankingMapper extends BaseMapper<SectionRanking> {

    List<SectionRankingVo> querySectionRankingList(@Param("query") SectionRankingDto query);

    long querySectionRankingListCount(@Param("query") SectionRankingDto query);

}
