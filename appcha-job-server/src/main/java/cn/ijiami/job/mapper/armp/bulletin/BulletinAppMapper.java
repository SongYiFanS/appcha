package cn.ijiami.job.mapper.armp.bulletin;


import org.apache.ibatis.annotations.Mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import cn.ijiami.job.entity.armp.bulletin.BulletinApp;

/**
 * @author zhangheng
 */
@Mapper
@DS("armpmysql")
public interface BulletinAppMapper extends BaseMapper<BulletinApp> {

}
