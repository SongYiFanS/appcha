package cn.ijiami.user.mapper;


import cn.ijiami.user.entity.Message;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 消息实体映射类
 *
 * @author penghairong
 * @data 2023-03-23
 *
 */
@Mapper
public interface MessageMapper extends BaseMapper<Message> {

}