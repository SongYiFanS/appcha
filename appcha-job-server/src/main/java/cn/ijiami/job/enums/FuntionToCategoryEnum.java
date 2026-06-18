package cn.ijiami.job.enums;

import com.alibaba.cloud.commons.lang.StringUtils;

import cn.ijiami.job.entity.es.FunctionCategoryEntity;

/**
 * 功能分类与39分类关联枚举
 * 
 * @author ZH
 *
 */
public enum FuntionToCategoryEnum {

	FUNC_100("100","影音播放-其它","1","在线影音类"),
	FUNC_94("94","影音播放-音乐","1","在线影音类"),
	FUNC_95("95","影音播放-视频","1","在线影音类"),
	FUNC_96("96","影音播放-铃声","2","实用工具类"),
	FUNC_97("97","影音播放-直播","3","网络直播类"),
	FUNC_98("98","影音播放-K歌","1","在线影音类"),
	FUNC_99("99","影音播放-收音机","2","实用工具类"),
	FUNC_101("101","系统工具-优化","4","安全管理类"),
	FUNC_102("102","系统工具-安全","4","安全管理类"),
	FUNC_103("103","系统工具-浏览器","2","实用工具类"),
	FUNC_104("104","系统工具-输入法","2","实用工具类"),
	FUNC_105("105","系统工具-root","4","安全管理类"),
	FUNC_106("106","系统工具-文件管理","4","安全管理类"),
	FUNC_107("107","系统工具-WiFi","2","实用工具类"),
	FUNC_108("108","系统工具-其它","2","实用工具类"),
	FUNC_109("109","拍摄美化-摄像","7","拍摄美化类"),
	FUNC_110("110","拍摄美化-相机","7","拍摄美化类"),
	FUNC_111("111","拍摄美化-图像处理","7","拍摄美化类"),
	FUNC_112("112","拍摄美化-相册","7","拍摄美化类"),
	FUNC_113("113","拍摄美化-搞怪","7","拍摄美化类"),
	FUNC_114("114","拍摄美化-其它","7","拍摄美化类"),
	FUNC_115("115","金融理财-银行","8","手机银行类"),
	FUNC_116("116","金融理财-记账","9","投资理财类"),
	FUNC_117("117","金融理财-彩票","9","投资理财类"),
	FUNC_118("118","金融理财-股票基金","9","投资理财类"),
	FUNC_119("119","金融理财-支付","10","网络支付类"),
	FUNC_120("120","金融理财-借贷","11","网络借贷类"),
	FUNC_121("121","金融理财-保险","9","投资理财类"),
	FUNC_122("122","金融理财-投资","9","投资理财类"),
	FUNC_123("123","金融理财-其它","9","投资理财类"),
	FUNC_124("124","网上购物-网上商城","12","网上购物类"),
	FUNC_125("125","网上购物-优惠团购","12","网上购物类"),
	FUNC_126("126","网上购物-快递物流","39","邮件快寄类"),
	FUNC_127("127","网上购物-全球导购","12","网上购物类"),
	FUNC_128("128","网上购物-其它","12","网上购物类"),
	FUNC_129("129","健康运动-减肥健身","13","运动健身类"),
	FUNC_130("130","健康运动-卫生医疗","14","卫生医疗类"),
	FUNC_131("131","健康运动-养生","13","运动健身类"),
	FUNC_132("132","健康运动-怀孕","15","女性健康类"),
	FUNC_133("133","健康运动-经期","15","女性健康类"),
	FUNC_134("134","健康运动-其它","13","运动健身类"),
	FUNC_135("135","生活实用-美食","16","本地生活类"),
	FUNC_137("137","生活实用-汽车","17","二手车交易类"),
	FUNC_138("138","生活实用-上门服务","16","本地生活类"),
	FUNC_139("139","生活实用-房产家居","16","本地生活类"),
	FUNC_140("140","生活实用-电影票","18","演出票务类"),
	FUNC_141("141","生活实用-小工具","2","实用工具类"),
	FUNC_142("142","生活实用-其它","16","本地生活类"),
	FUNC_187("187","生活实用-智能穿戴","2","实用工具类"),
	FUNC_143("143","育儿亲子-育儿","19","育儿亲子类"),
	FUNC_144("144","育儿亲子-儿歌","19","育儿亲子类"),
	FUNC_145("145","育儿亲子-早教","19","育儿亲子类"),
	FUNC_146("146","育儿亲子-少儿百科","19","育儿亲子类"),
	FUNC_147("147","育儿亲子-少儿游戏","19","育儿亲子类"),
	FUNC_148("148","育儿亲子-少儿故事","19","育儿亲子类"),
	FUNC_149("149","育儿亲子-其它","19","育儿亲子类"),
	FUNC_150("150","主题壁纸-主题","2","实用工具类"),
	FUNC_151("151","主题壁纸-壁纸","2","实用工具类"),
	FUNC_152("152","主题壁纸-动态壁纸","2","实用工具类"),
	FUNC_153("153","主题壁纸-桌面美化","2","实用工具类"),
	FUNC_154("154","主题壁纸-字体","2","实用工具类"),
	FUNC_155("155","主题壁纸-锁屏","2","实用工具类"),
	FUNC_156("156","主题壁纸-其它","2","实用工具类"),
	FUNC_157("157","资讯阅读-新闻","20","新闻资讯类"),
	FUNC_158("158","资讯阅读-漫画","21","电子图书类"),
	FUNC_159("159","资讯阅读-电子书","21","电子图书类"),
	FUNC_160("160","资讯阅读-笑话","21","电子图书类"),
	FUNC_161("161","资讯阅读-听书","21","电子图书类"),
	FUNC_162("162","资讯阅读-其它","21","电子图书类"),
	FUNC_163("163","旅游出行-地图导航","22","地图导航类"),
	FUNC_164("164","旅游出行-旅行攻略","23","旅游服务类"),
	FUNC_165("165","旅游出行-购票","24","交通票务类"),
	FUNC_166("166","旅游出行-住宿","25","酒店服务类"),
	FUNC_167("167","旅游出行-用车租车","26","用车服务类"),
	FUNC_168("168","旅游出行-公交地铁","26","用车服务类"),
	FUNC_169("169","旅游出行-其它","23","旅游服务类"),
	FUNC_170("170","办公学习-办公","27","办公商务类"),
	FUNC_171("171","办公学习-云盘存储","28","邮箱云盘类"),
	FUNC_172("172","办公学习-邮箱","28","邮箱云盘类"),
	FUNC_173("173","办公学习-笔记","28","邮箱云盘类"),
	FUNC_174("174","办公学习-招聘求职","29","求职招聘类"),
	FUNC_175("175","办公学习-学习","30","学习教育类"),
	FUNC_176("176","办公学习-考试","30","学习教育类"),
	FUNC_177("177","办公学习-驾考","30","学习教育类"),
	FUNC_178("178","办公学习-语言","30","学习教育类"),
	FUNC_179("179","办公学习-翻译","30","学习教育类"),
	FUNC_180("180","办公学习-其它","30","学习教育类"),
	FUNC_181("181","系统驱动-手机驱动","31","系统驱动类"),
	FUNC_182("182","系统驱动-手机系统","31","系统驱动类"),
	FUNC_183("183","辅助软件-辅助软件","32","辅助软件类"),
	FUNC_88("88","社交通讯-聊天","33","即时通信类"),
	FUNC_89("89","社交通讯-社交","33","即时通信类"),
	FUNC_90("90","社交通讯-婚恋","34","婚恋相亲类"),
	FUNC_91("91","社交通讯-通讯","33","即时通信类"),
	FUNC_92("92","社交通讯-私密","33","即时通信类"),
	FUNC_93("93","社交通讯-其它","33","即时通信类"),
	FUNC_9("9","角色扮演","35","网络游戏类"),
	FUNC_3("3","休闲益智","35","网络游戏类"),
	FUNC_8("8","经营养成","35","网络游戏类"),
	FUNC_4("4","动作射击","35","网络游戏类"),
	FUNC_6("6","网络游戏","35","网络游戏类"),
	FUNC_10("10","体育竞技","35","网络游戏类"),
	FUNC_5("5","赛车竞速","35","网络游戏类"),
	FUNC_7("7","棋牌桌游","35","网络游戏类"),
	FUNC_11("11","模拟辅助","35","网络游戏类"),
	FUNC_185("185","其它游戏","35","网络游戏类"),
	FUNC_2("2","游戏","35","网络游戏类")
	;

	private String functionId;

	private String functionName;

	private String categoryId;

	private String categoryName;

	private FuntionToCategoryEnum(String functionId, String functionName, String categoryId, String categoryName) {
		this.functionId = functionId;
		this.functionName = functionName;
		this.categoryId = categoryId;
		this.categoryName = categoryName;
	}

	public String getFunctionId() {
		return functionId;
	}

	public void setFunctionId(String functionId) {
		this.functionId = functionId;
	}

	public String getFunctionName() {
		return functionName;
	}

	public void setFunctionName(String functionName) {
		this.functionName = functionName;
	}

	public String getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(String categoryId) {
		this.categoryId = categoryId;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public void setCategoryName(String categoryName) {
		this.categoryName = categoryName;
	}

	public static FuntionToCategoryEnum getEnum(FunctionCategoryEntity functionCategoryEntity) {
		//所有游戏划分到网络游戏类
		if(StringUtils.isNotBlank(functionCategoryEntity.getCategoryFirstId()) && FUNC_2.functionId.equals(functionCategoryEntity.getCategoryFirstId())) {
			return FUNC_2;
		}
		if(StringUtils.isBlank(functionCategoryEntity.getId())) {
			return null;
		}
		FuntionToCategoryEnum[] values = FuntionToCategoryEnum.values();
		for (FuntionToCategoryEnum value : values) {
			if (value.functionId.equals(functionCategoryEntity.getId())) {
				return value;
			}
		}
		return null;
	}

}
