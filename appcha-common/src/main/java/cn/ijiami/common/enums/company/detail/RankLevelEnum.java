package cn.ijiami.common.enums.company.detail;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 排名情况枚举
 *
 * @author moxiaoning
 * @date 2025/2/25
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum RankLevelEnum implements BaseValueEnum {

    /***/
    EXCELLENT(1, "优秀"),
    GOOD(2, "良好"),
    GENERAL(3, "一般"),
    POOR(4, "较差"),
    NODATA(5,"--");

    private int value;
    private String name;

    private RankLevelEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static RankLevelEnum getItem(int value) {
        for (RankLevelEnum item : values()) {
            if (item.getValue() == value) {
                return item;
            }
        }
        return null;
    }

    public static RankLevelEnum getItemByName(String name) {
        for (RankLevelEnum item : values()) {
            if (item.toString().equals(name)) {
                return item;
            }
        }
        return null;
    }

    public static RankLevelEnum evaluatePerformance(double percentage) {
        if (percentage >= 90) {
            return RankLevelEnum.EXCELLENT;
        } else if (percentage >= 80) {
            return RankLevelEnum.GOOD;
        } else if (percentage >= 60) {
            return RankLevelEnum.GENERAL;
        } else {
            return RankLevelEnum.POOR;
        }
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public int itemValue() {
        return 0;
    }

    @Override
    public String itemName() {
        return null;
    }
}
