package cn.ijiami.job.mapper;

import cn.ijiami.job.entity.doris.AppChannelCommentDetail;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author dzy
 */
@Mapper
@DS("doris")
public interface AppChannelCommentDetailMapper extends BaseMapper<AppChannelCommentDetail> {
}
