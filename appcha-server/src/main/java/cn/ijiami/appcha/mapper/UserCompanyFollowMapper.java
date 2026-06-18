package cn.ijiami.appcha.mapper;

import cn.ijiami.appcha.entity.UserCompanyFollow;
import cn.ijiami.common.vo.UserCompanyFollowQueryVo;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户关注公司表 Mapper 接口
 * </p>
 *
 * @author hj
 * @since 2026-04-22
 */
@Mapper
@DS("mysql")
public interface UserCompanyFollowMapper extends BaseMapper<UserCompanyFollow> {

    IPage<UserCompanyFollowQueryVo> queryUserCompanyFollowPage(Page<UserCompanyFollowQueryVo> page, @Param("userId") Long userId);

    //当前正被关注的企业列表
    List<String> focusCompanyIds(@Param("userId")Long userId);

    /**
     * 增加异动次数
     * @param id
     */
    void addChangeNum(@Param("id")Long id);
    //减少未读次数
    void reduceUnChangeNum(@Param("id")Long id,@Param("num")Integer num);

    //统计未读次数
    Long unreadAllTotal(@Param("userId")Long userId);



}
