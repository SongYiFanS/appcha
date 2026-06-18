package cn.ijiami.appcha.mapper;

import cn.ijiami.appcha.entity.UserAppFollowVersionChangeRecord;
import cn.ijiami.common.vo.FocusChangeRecordVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 用户关注企业异动记录 Mapper 接口
 * </p>
 *
 * @author hj
 * @since 2026-04-27
 */
@Mapper
public interface UserAppFollowVersionChangeRecordMapper extends BaseMapper<UserAppFollowVersionChangeRecord> {
    IPage<FocusChangeRecordVO> queryListByFollowId(Page<FocusChangeRecordVO> page, @Param("userAppFollowId") Long ususerAppFollowIderId);

}
