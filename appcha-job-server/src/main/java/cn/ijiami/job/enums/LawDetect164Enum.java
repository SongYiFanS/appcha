package cn.ijiami.job.enums;

public enum LawDetect164Enum {
	
	

	 /**
     * 欺诈诱导强迫行为
     */
    FRAUDULENT_INDUCED_COERCIVE_BEHAVIOR(496,"7","欺诈误导强迫行为"),


    /**
     * 欺诈诱导强迫行为
     */
    FRAUDULENT_INDUCED_COERCIVE_BEHAVIOR_F(497,"7","欺诈误导强迫行为"),

    /**
     * 欺诈诱导强迫行为
     */
    FRAUDULENT_INDUCED_COERCIVE_BEHAVIOR_D(4,"7","欺诈误导强迫行为"),
    ILLEGAL_COLLECTION_PERSONAL_INFO(6,"2","违规收集个人信息"),
    OVER_RANGE_COLLECTION_PERSONAL_INFO(7,"1","超范围收集个人信息"),
    ILLEGAL_USE_PERSONAL_INFO(8,"3","违规使用个人信息"),
    FORCE_USER_USE_DIRECTED_PUSH_FUNCTION(9,"4","强制用户使用定向推送功能"),
    APP_ASSOCIATED_STARTUP_AND_FREQUENT_SELF_STARTUP(11,"5","app频繁自启动和关联启动"),
    APP_FORCES_FREQUENT_EXCESSIVE_PERMISSION(10,"6","App强制、频繁、过度索取权限");

	
    LawDetect164Enum(Integer id, String type, String name) {
        this.id = id;
        this.type = type;
        this.name = name;
    }

    private Integer id;

    private String type;

    private String name;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public static String getValue(Integer id){
        LawDetect164Enum[] arr$ = values();
        int len$ = arr$.length;
        for (int i$ = 0; i$ < len$; ++i$) {
            LawDetect164Enum mode = arr$[i$];
            if (mode.getId().equals(id)) {
                return mode.getType();
            }
        }
        return null;
    }
    
    
    public static LawDetect164Enum getByType(String type){
        LawDetect164Enum[] arr$ = values();
        int len$ = arr$.length;
        for (int i$ = 0; i$ < len$; ++i$) {
            LawDetect164Enum mode = arr$[i$];
            if (mode.getType().equals(type)) {
                return mode;
            }
        }
        return null;
    }
	
}
