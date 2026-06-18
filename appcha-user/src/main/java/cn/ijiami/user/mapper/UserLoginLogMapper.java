package cn.ijiami.user.mapper;

import cn.ijiami.user.entity.UserLoginLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 账户登录日志实体映射类
 *
 * @author penghairong
 * @data 2023-05-25
 *
 */
@Mapper
public interface UserLoginLogMapper extends BaseMapper<UserLoginLog> {

}