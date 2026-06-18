package cn.ijiami.job.mapper;

import cn.ijiami.job.entity.doris.AppMonthMarketShare;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author syf
 * @date 2025-5-14 16:17
 */
@Mapper
@DS("doris")
public interface AppMonthMarketShareMapper extends BaseMapper<AppMonthMarketShare> {
}
