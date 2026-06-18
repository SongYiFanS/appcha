package cn.ijiami.job.enums;

/**
 * 企业数字资产计算状态
 */
public enum CompanyDataAssetStatusEnum {

    /**
     * 企业没有数据资产
     */
    NO_DATA_ASSET(0, "企业没有数据资产"),
    /**
     * 有数字资产未计算数据
     */
    HAS_DIGITAL_ASSET_NO_COMPUTED_DATA(1, "有数字资产未计算数据"),

    /**
     * 企业有数字资产并已计算
     */
    HAS_COMPUTED_DATA(2, "企业有数字资产并已计算");


    /**
     * 数据资产计算状态
     */
    private Integer type;

    /**
     * 描述
     */
    private String describe;


    CompanyDataAssetStatusEnum(Integer type, String describe) {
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


	public static CompanyDataAssetStatusEnum getEnum(Integer code) {
		CompanyDataAssetStatusEnum[] values = CompanyDataAssetStatusEnum.values();
        for (CompanyDataAssetStatusEnum value : values) {
            if (code.equals(value.getType())) {
                return value;
            }
        }
        return null;
    }

}
