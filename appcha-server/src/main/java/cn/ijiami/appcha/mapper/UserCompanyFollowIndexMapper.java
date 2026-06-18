package cn.ijiami.appcha.mapper;

import cn.ijiami.appcha.entity.UserCompanyFollowIndex;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户关注公司指数表 Mapper 接口
 * </p>
 *
 * @author hj
 * @since 2026-04-23
 */
@Mapper
public interface UserCompanyFollowIndexMapper extends BaseMapper<UserCompanyFollowIndex> {

    List<UserCompanyFollowIndex> queryUserCompanyFollowIndexByCompanyId(@Param("companyId")String companyId);

}
