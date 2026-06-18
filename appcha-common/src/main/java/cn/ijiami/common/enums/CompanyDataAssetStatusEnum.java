package cn.ijiami.common.enums;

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
    HAS_COMPUTED_DATA(2, "企业有数字资产并已计算"),

    /**
     * 企业有数字资产并已计算
     */
    NOTIFY_USER_ENTERPRISE_DATA_ASSET(4, "整理完成后应用查将通过短信发送至您的手机"),

    /**
     * 企业没有数据资产
     */
    NO_AZ_IOS(3, "您查询的企业暂无Android或iOS应用，因此部分模块无法显示数据。当前应用查仅支持拥有这两类应用的企业进行全量数据展示。");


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
