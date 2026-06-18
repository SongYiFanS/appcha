package cn.ijiami.appcha.entity.enums;

import cn.ijiami.common.enums.company.detail.AppTypeEnum;
import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;

/*** @ClassName ReportStatus
 * @Description TODO
 * @Author dds
 * @Date 2025/9/10 17:30
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum ReportStatus {
    // 0 草稿, 1初始化, 2执行中, 3执行完成
    DRAFT(0, "草稿"),

    DATA_PREPARATION(-1, "数据准备中"),
    INITIALIZATION(1, "初始化"),
    EXECUTING(2, "执行中"),

    REPORT_FINISH(3, "ai报告创建完成"),
    COMPLETED(4, "执行完成");

    // 加什么主键跟数据库交互中是取 int类型
    @EnumValue
    private Integer value;
    private String name;
    ReportStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public void setName(String name) {
        this.name = name;
    }

    @JsonCreator
    public static ReportStatus getItem(int value) {
        for (ReportStatus item : values()) {
            if (item.getValue() == value) {
                return item;
            }
        }
        return null;
    }
}
