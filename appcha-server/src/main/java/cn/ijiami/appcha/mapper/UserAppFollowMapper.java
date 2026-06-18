package cn.ijiami.appcha.mapper;

import cn.ijiami.appcha.entity.UserAppFollow;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户关注应用表 Mapper 接口
 * </p>
 *
 * @author hj
 * @since 2026-04-27
 */
@Mapper
@DS("mysql")
public interface UserAppFollowMapper extends BaseMapper<UserAppFollow> {
    IPage<UserAppFollow> queryUserAppFollowPage(Page<UserAppFollow> page, @Param("userId") Long userId);

    /**
     * 增加异动次数
     * @param id
     */
    void addChangeNum(@Param("id")Long id);
    //减少未读次数
    void reduceUnChangeNum(@Param("id")Long id,@Param("num")Integer num);

    List<String> focusAppIds(@Param("userId")Long userId);

    Long unreadTotal(@Param("userId")Long userId);
}
