package cn.ijiami.appcha.mapper.doris;

import cn.ijiami.appcha.entity.doris.AppChannelComment;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author dzy
 */
@Mapper
@DS("doris")
public interface AppChannelCommentMapper extends BaseMapper<AppChannelComment> {
}
