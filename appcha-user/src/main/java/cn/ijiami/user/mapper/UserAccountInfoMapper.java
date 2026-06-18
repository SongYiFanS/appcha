package cn.ijiami.user.mapper;

import cn.ijiami.common.dto.UserAccountInfoAmountDto;
import cn.ijiami.user.entity.UserAccountInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 账户扩展信息实体映射类
 *
 * @author penghairong
 * @data 2023-03-17
 *
 */
@Mapper
public interface UserAccountInfoMapper extends BaseMapper<UserAccountInfo> {

    /**
     * 添加用户累积消费金额
     * @param userAccountInfoAmountDto
     * @return
     */
    void updateUserAmount(UserAccountInfoAmountDto userAccountInfoAmountDto);

}