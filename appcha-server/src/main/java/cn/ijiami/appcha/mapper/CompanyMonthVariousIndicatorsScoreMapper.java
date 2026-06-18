package cn.ijiami.appcha.mapper;

import cn.ijiami.appcha.entity.statistics.CompanyMonthVariousIndicatorsScore;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@DS("doris")
@Mapper
public interface CompanyMonthVariousIndicatorsScoreMapper extends BaseMapper<CompanyMonthVariousIndicatorsScore> {
}
