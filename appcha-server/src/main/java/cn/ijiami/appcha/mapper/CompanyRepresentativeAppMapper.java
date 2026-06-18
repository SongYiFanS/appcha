package cn.ijiami.appcha.mapper;

import cn.ijiami.appcha.entity.CompanyRepresentativeApp;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author syf
 * @date 2025-12-23 16:22
 */
@Mapper
@DS("doris")
public interface CompanyRepresentativeAppMapper extends BaseMapper<CompanyRepresentativeApp> {
}
