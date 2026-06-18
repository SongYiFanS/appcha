package cn.ijiami.appcha.mapper.armp.section;

import cn.ijiami.appcha.entity.armp.section.SectionInfo;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;


/**
 * @author syf
 * @date 2025-10-30 14:45
 */

@Mapper
@DS("armpmysql")
public interface SectionInfoMapper extends BaseMapper<SectionInfo> {



}
