package cn.ijiami.job.mapper;

import cn.ijiami.job.entity.doris.CompanyHistoryDownload;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;


/**
 * @author syf
 * @date 2025-5-12 14:36
 */

@Mapper
@DS("doris")
public interface CompanyHistoryDownloadMapper extends BaseMapper<CompanyHistoryDownload> {


}
