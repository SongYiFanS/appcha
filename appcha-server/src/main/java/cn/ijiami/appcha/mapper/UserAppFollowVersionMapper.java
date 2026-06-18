package cn.ijiami.appcha.mapper;

import cn.ijiami.appcha.entity.UserAppFollowVersion;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.access.method.P;

import java.util.List;

/**
 * <p>
 * 用户关注应用版本表 Mapper 接口
 * </p>
 *
 * @author hj
 * @since 2026-04-27
 */
@Mapper
public interface UserAppFollowVersionMapper extends BaseMapper<UserAppFollowVersion> {
    List<UserAppFollowVersion> queryUserAppFollowIndexByAppId(@Param("appId") String appId);
}
