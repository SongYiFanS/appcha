package cn.ijiami.appcha.mapper.armp.category;

import cn.ijiami.appcha.entity.armp.category.CategoryNew;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@DS("armpmysql")
@Mapper
public interface CategoryNewMapper extends BaseMapper<CategoryNew> {
}
