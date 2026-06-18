package cn.ijiami.user.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/*** @ClassName MessageInfo
 * @Description 短信的 信息
 * @Author dds
 * @Date 2025/9/22 17:10
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class MessageInfo {
    /**
     * 电话号码
     */
    private String phone;

    /**
     * 模板id
     */
    private String templateId;

    /**
     * 模板参数
     */
    private Map<String, String> param;

    /**
     * 签名
     */
    private String signId;
}
