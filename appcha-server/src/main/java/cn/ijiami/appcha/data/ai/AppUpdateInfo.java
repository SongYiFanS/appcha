package cn.ijiami.appcha.data.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName AppUpdateInfo
 * @Description app更新的 信息
 * @Author dds
 * @Date 2025/9/1 14:58
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppUpdateInfo {

    /**
     * app名称
     */
    private String appName;

    /**
     * 运营状态
     */
    private String operationStatus;

    /**
     * 下载月度数据
     */
    private List<DownloadVolumeMonth> downloadVolumeMonthList;
}
