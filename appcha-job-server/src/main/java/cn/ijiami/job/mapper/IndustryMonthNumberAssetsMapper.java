package cn.ijiami.job.mapper;

import cn.ijiami.job.entity.doris.IndustryMonthNumberAssets;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/*** @ClassName IndustryMonthNumberAssetsMapper
 * @Description 行业数字资产月度的mapper
 * @Author dds
 * @Date 2025/5/16 14:48
 */
@DS("doris")
@Mapper
public interface IndustryMonthNumberAssetsMapper extends BaseMapper<IndustryMonthNumberAssets> {
}
