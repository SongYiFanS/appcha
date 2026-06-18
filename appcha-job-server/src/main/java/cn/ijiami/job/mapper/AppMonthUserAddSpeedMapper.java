package cn.ijiami.job.mapper;

import cn.ijiami.job.entity.doris.AppMonthUserAddSpeed;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author syf
 * @date 2025-11-13 10:43
 */

@Mapper
@DS("doris")
public interface AppMonthUserAddSpeedMapper extends BaseMapper<AppMonthUserAddSpeed> {
}
