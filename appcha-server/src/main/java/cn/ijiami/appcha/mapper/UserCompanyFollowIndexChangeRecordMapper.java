package cn.ijiami.appcha.mapper;

import cn.ijiami.appcha.entity.UserCompanyFollowIndexChangeRecord;
import cn.ijiami.common.vo.FocusChangeRecordVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 用户关注企业异动记录 Mapper 接口
 * </p>
 *
 * @author hj
 * @since 2026-04-23
 */
@Mapper
public interface UserCompanyFollowIndexChangeRecordMapper extends BaseMapper<UserCompanyFollowIndexChangeRecord> {

    Page<FocusChangeRecordVO> queryListByFollowId(Page<FocusChangeRecordVO> page, @Param("userCompanyFollowId")Long userCompanyFollowId);

}
