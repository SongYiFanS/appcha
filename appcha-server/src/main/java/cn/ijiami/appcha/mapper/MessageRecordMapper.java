package cn.ijiami.appcha.mapper;

import cn.ijiami.appcha.entity.MessageRecord;
import cn.ijiami.common.dto.MessagePageMapperDTO;
import cn.ijiami.common.vo.MessagePageVo;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 消息记录 Mapper 接口
 * </p>
 *
 * @author hj
 * @since 2026-05-08
 */
@Mapper
@DS("mysql")
public interface MessageRecordMapper extends BaseMapper<MessageRecord> {
    IPage<MessagePageVo> queryMessagePageVoPage(Page<MessagePageVo> page, @Param("query") MessagePageMapperDTO messagePageMapperDTO, @Param("userId")Long userId);

}
