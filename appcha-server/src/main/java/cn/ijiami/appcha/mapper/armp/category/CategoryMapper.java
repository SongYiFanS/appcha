package cn.ijiami.appcha.mapper.armp.category;

import cn.ijiami.appcha.entity.armp.category.Category;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/*** @ClassName CategoryMapper
 * @Description 分类操作的mapper
 * @Author dds
 * @Date 2025/9/5 14:25
 */
@DS("armpmysql")
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
    // 基于@Select的方式写个方法，查询总数量
    @Select("select count(*) from zy_bmp_category")
    int selectCount();
}
