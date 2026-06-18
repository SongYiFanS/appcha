package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/*** @ClassName PlatformPenetrateRatioVo
 * @Description 平台渗透率的返回类
 * @Author dds
 * @Date 2025/5/12 14:29
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "PlatformPenetrateRatioVo", description = "平台渗透率列表")
public class PlatformPenetrateRatioVo {
    private List<PlatformAssetsNumVo> platformAssetsNumVos;
}
