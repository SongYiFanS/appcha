package cn.ijiami.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/*** @ClassName AiIndex
 * @Description TODO
 * @Author dds
 * @Date 2025/8/13 9:09
 */
public enum AiIndex {
    // 应用下载量
    // 市场占有率
    // 竞争力
    // 曝光次数
    // 应用口碑
    // 用户增长速度
    USER_SCALE("应用下载量", "user_scale"),
    MARKET_SHARE("市场占有率", "market_share"),
    COMPETITIVENESS("竞争力", "competitiveness"),
    APP_POPULARITY("曝光次数", "popularity"),
    APP_KOWLEDGE("应用口碑", "app_kouwei"),
    USER_ADD_SPEED("用户增长速度", "user_growth_speed");
    private String name;

    private String value;

    AiIndex(String name, String value) {
        this.name = name;
        this.value = value;
    }

    // 添加 getter 方法用于序列化
    @JsonValue
    public String getName() {
        return name;
    }

    // 通过value获取枚举
    public static AiIndex getByValue(String value) {
        for (AiIndex aiIndex : AiIndex.values()) {
            if (aiIndex.value.equals(value)) {
                return aiIndex;
            }
        }
        return null;
    }


}
