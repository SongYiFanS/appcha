package cn.ijiami.job.mapper;

import cn.ijiami.job.entity.doris.CompanyIndustryMonthAssets;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DS("doris")
public interface CompanyIndustryMonthAssetsMapper extends BaseMapper<CompanyIndustryMonthAssets> {
}
