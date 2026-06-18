package cn.ijiami.job.mapper.armp.icp;


import org.apache.ibatis.annotations.Mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import cn.ijiami.job.entity.armp.icp.IcpWebFind;

/**
 * @author zhangheng
 */
@Mapper
@DS("armpmysql")
public interface IcpWebFindMapper extends BaseMapper<IcpWebFind> {

}
