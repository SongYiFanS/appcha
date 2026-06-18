package cn.ijiami.appcha.mapper.armp;

import cn.ijiami.appcha.entity.armp.AppCrossPlatformRelation;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author syf
 * @date 2026-3-19 9:39
 */

@Mapper
@DS("armpmysql")
public interface AppCrossPlatformRelationMapper extends BaseMapper<AppCrossPlatformRelation> {
}
