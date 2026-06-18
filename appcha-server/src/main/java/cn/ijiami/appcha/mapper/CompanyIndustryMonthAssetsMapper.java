package cn.ijiami.appcha.mapper;

import cn.ijiami.appcha.entity.CompanyIndustryMonthAssets;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DS("doris")
public interface CompanyIndustryMonthAssetsMapper extends BaseMapper<CompanyIndustryMonthAssets> {
}
