package cn.ijiami.job.mapper;

import cn.ijiami.job.entity.doris.AppChannelCommentSummary;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author dzy
 */
@Mapper
@DS("doris")
public interface AppChannelCommentSummaryMapper extends BaseMapper<AppChannelCommentSummary>{
}
