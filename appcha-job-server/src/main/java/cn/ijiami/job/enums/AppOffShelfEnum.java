package cn.ijiami.job.enums;

/**
 * 下架状态
 * 
 * @author ZH
 *
 */
public enum AppOffShelfEnum {

    /**
     * 已下架
     */
    OFF(1, "已下架"),
    /**
     * 未下架
     */
    ON(2, "未下架");

	
    /**
     * 是否下架
     */
    private Integer type;

    /**
     * 描述
     */
    private String describe;
    

    AppOffShelfEnum(Integer type, String describe) {
        this.type = type;
        this.describe = describe;
    }


	public Integer getType() {
		return type;
	}


	public void setType(Integer type) {
		this.type = type;
	}


	public String getDescribe() {
		return describe;
	}


	public void setDescribe(String describe) {
		this.describe = describe;
	}


	public static AppOffShelfEnum getEnum(Integer code) {
		AppOffShelfEnum[] values = AppOffShelfEnum.values();
        for (AppOffShelfEnum value : values) {
            if (code.equals(value.getType())) {
                return value;
            }
        }
        return null;
    }

}
