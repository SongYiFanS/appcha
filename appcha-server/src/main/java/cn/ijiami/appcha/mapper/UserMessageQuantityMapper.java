package cn.ijiami.appcha.mapper;

import cn.ijiami.appcha.entity.UserMessageQuantity;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 用户消息数量统计 Mapper 接口
 * </p>
 *
 * @author hj
 * @since 2026-05-08
 */
@Mapper
@DS("mysql")
public interface UserMessageQuantityMapper extends BaseMapper<UserMessageQuantity> {
    void addChangeNum(@Param("userId")Long userId);
    //减少未读次数
    void reduceUnChangeNum(@Param("userId")Long id,@Param("num")Integer num);
}
