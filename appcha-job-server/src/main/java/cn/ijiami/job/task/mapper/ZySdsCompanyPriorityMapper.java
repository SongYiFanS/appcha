package cn.ijiami.job.task.mapper;

import cn.ijiami.job.task.entity.ZySdsCompanyPriority;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 爬虫企业数据采集优先级表 Mapper 接口
 * </p>
 *
 * @author dds
 * @since 2025-07-25
 */
@Mapper
@DS("armpmysql")
public interface ZySdsCompanyPriorityMapper extends BaseMapper<ZySdsCompanyPriority> {

}
