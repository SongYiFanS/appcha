package cn.ijiami.appcha.mapper.doris;

import cn.ijiami.appcha.entity.doris.AppchaChannelDownloads;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author syf
 * @date 2025-11-12 14:36
 */

@DS("doris")
@Mapper
public interface AppchaChannelDownloadsMapper extends BaseMapper<AppchaChannelDownloads> {
}
