package cn.ijiami.appcha.mapper.armp.channel;

import cn.ijiami.appcha.entity.armp.channel.ChannelInfo;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author dzy
 */
@Mapper
@DS("armpmysql")
public interface ChannelInfoMapper extends BaseMapper<ChannelInfo> {
}
