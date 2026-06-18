package cn.ijiami.common.vo.enums;

/*** @ClassName InfluenceType
 * @Description TODO
 * @Author dds
 * @Date 2025/6/3 9:30
 */
public enum InfluenceType {
    // 数字资产影响力
    // 品牌影响力
    // 用户口碑
    // 企业口碑
    BRAND_EXPOSURE("数字资产影响力"),
    COMPANY_EXPOSURE("品牌影响力"),
    USER_FEELING("用户口碑"),
    COMPANY_KOWLEDGE("企业口碑");
    private String name;

    InfluenceType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
