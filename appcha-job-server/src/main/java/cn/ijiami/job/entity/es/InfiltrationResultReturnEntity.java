package cn.ijiami.job.entity.es;

import java.io.Serializable;

/**
 * @Author: LIH
 * @Date: 2021-8-26 下午 6:51
 */
public class InfiltrationResultReturnEntity implements Serializable {

    public static final InfiltrationResultReturnEntity YES = new InfiltrationResultReturnEntity("0", "安全");
    public static final InfiltrationResultReturnEntity NO = new InfiltrationResultReturnEntity("1", "存在风险");
    private static final long serialVersionUID = -1982568128676216316L;

    private String value;
    private String name;

    public InfiltrationResultReturnEntity() {}

    public InfiltrationResultReturnEntity(String value, String name) {
        this.value = value;
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
