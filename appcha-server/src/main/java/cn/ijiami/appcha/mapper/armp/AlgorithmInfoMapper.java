package cn.ijiami.appcha.mapper.armp;

import cn.ijiami.appcha.entity.armp.AlgorithmInfo;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author syf
 * @date 2026-3-13 15:28
 */
@Mapper
@DS("armpmysql")
public interface AlgorithmInfoMapper extends BaseMapper<AlgorithmInfo>{
}
