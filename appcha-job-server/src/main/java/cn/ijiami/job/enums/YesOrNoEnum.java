package cn.ijiami.job.enums;

/**
 * 
 * @author ZH
 *
 */
public enum YesOrNoEnum {

    /**
     * 是
     */
    YES(1, "是"),
    /**
     * 否
     */
    NO(0, "否");

	
    /**
     * 类型
     */
    private Integer value;

    /**
     * 描述
     */
    private String describe;
    


	YesOrNoEnum(Integer value, String describe) {
		this.value = value;
        this.describe = describe;
	}


	public Integer getValue() {
		return value;
	}

	public void setValue(Integer value) {
		this.value = value;
	}




	public String getDescribe() {
		return describe;
	}


	public void setDescribe(String describe) {
		this.describe = describe;
	}


	public static YesOrNoEnum getEnum(Integer type) {
		YesOrNoEnum[] values = YesOrNoEnum.values();
        for (YesOrNoEnum value : values) {
            if (type.equals(value.getValue())) {
                return value;
            }
        }
        return null;
    }

}
