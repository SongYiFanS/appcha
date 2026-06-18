package cn.ijiami.common.vo.enums;

/*** @ClassName IndexType
 * @Description TODO
 * @Author dds
 * @Date 2025/5/16 9:46
 */
public enum IndexType {
    // 平台渗透率
    // 渠道覆盖率
    // 分类多样性
    // 数字资产规模
    PENETRATION_RATE("平台渗透率"),
    CHANNEL_COVERAGE("渠道覆盖率"),
    INDUSTRY_DIVERSITY("分类多样性"),
    NUMBER_ASSETS_MATRIX_SCALE("数字资产规模");
    private String name;

    IndexType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
