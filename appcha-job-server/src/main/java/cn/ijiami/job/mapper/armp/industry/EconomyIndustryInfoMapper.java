package cn.ijiami.job.mapper.armp.industry;


import org.apache.ibatis.annotations.Mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import cn.ijiami.job.entity.armp.industry.EconomyIndustryInfo;


/**
 * @author zhangheng
 */
@Mapper
@DS("armpmysql")
public interface EconomyIndustryInfoMapper extends BaseMapper<EconomyIndustryInfo> {
	
}
