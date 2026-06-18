package cn.ijiami.appcha.data.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName AppUpdateInfoData
 * @Description TODO
 * @Author dds
 * @Date 2025/9/3 15:14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppUpdateInfoData {

    /**
     * 企业名称
     */
    private String enterpriseName;

    /**
     * app更新的信息测网速专家
     */
    private List<AppUpdateInfo> appInfos;
}
