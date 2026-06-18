package cn.ijiami.appcha.data.ai;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName DownloadVolumeMonth
 * @Description 下载量的月度信息
 * @Author dds
 * @Date 2025/9/1 15:03
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DownloadVolumeMonth {
    // 下载量
    @ApiModelProperty("下载量")
    private String downloadVolume;

    // 月份
    @ApiModelProperty("月份")
    private Integer month;
}
