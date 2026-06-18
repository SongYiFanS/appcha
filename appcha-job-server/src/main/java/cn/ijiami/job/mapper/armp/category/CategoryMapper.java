package cn.ijiami.job.mapper.armp.category;

import cn.ijiami.job.entity.armp.category.Category;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.repository.query.Param;

import java.util.List;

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

    /*@Select("select * from zy_bmp_category")
    List<Category> selectList();

    @Select({
            "<script>",
            "SELECT * FROM zy_bmp_category",
            "WHERE id IN",
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>",
            "#{id}",
            "</foreach>",
            "</script>"
    })
    List<Category> selectListByIds(@Param("ids") List<String> ids);*/
}
