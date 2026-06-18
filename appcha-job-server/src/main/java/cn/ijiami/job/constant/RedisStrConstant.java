package cn.ijiami.job.constant;

/**
 * @author zhangheng
 */
public class RedisStrConstant {

//	/**
//	 * 用来缓存appname名称个数的key
//	 * 
//	 * 应用查相同企业下相同app名称，折线图显示会有问题，这里定制处理重复的企业名称，相同app名称后+阿拉伯数字
//	 */
//	public static final String STR_APPCHA_APPNAME_NUM_MAP = "appcha:app_name_num_map:name";

	/**
	 * 用来记录全量离线任务是否完成 0：运行中，1：完成
	 */
	public static final String STR_APPCHA_APPNAME_OFFLINE_TASK = "appcha:offline_task";

	/**
	 * 离线任务全量队列 存企业id
	 */
	public static final String STR_APPCHA_APP_OFFLINE_TASK_ALL = "appcha:offline_task_all";

	/**
	 * 离线任务生产者锁
	 */
	public static final String STR_APPCHA_APPNAME_OFFLINE_TASK_LOCK = "appcha:offline_task_producer_lock";

	/**
	 * 基于行业离线任务锁
	 */
	public static final String STR_APPCHA_INDUSTRY_OFFLINE_LOCK = "appcha:industry_offline_lock";

	/**
	 * 行业下数字资产全量任务锁
	 */
	public static final String STR_APPCHA_INDUSTRY_NUMBER_ASSETS_TASK_LOCK = "appcha:industry_number_assets_task_lock";

	/**
	 * 应用爬虫增量离线任务队列
	 */
	public static final String STR_APPCHA_APP_REPTILE_INCREMENT_OFFLINE_TASK = "appcha:app_reptile_increment_offline_task";
	/**
	 * 企业爬虫增量离线任务队列
	 */
	public static final String STR_APPCHA_COMPANY_REPTILE_INCREMENT_OFFLINE_TASK = "appcha:company_reptile_increment_offline_task";

	/**
	 * 应用没有企业离线任务锁
	 */
	public static final String STR_APPCHA_APP_NO_COMPANY_OFFLINE_TASK_LOCK = "appcha:app_no_company_offline_task_lock";

	/**
	 * 全量应用数据新增疑系标签任务锁
	 */
	public static final String STR_APPCHA_APP_SUSPECTED_TO_BE_LABEL_TASK = "appcha:app_suspected_to_be_label_task";

	public static final String APP_INDUSTRY_CLEAN_QUEUE = "appcha:economy_industry_super_vip_app_priority";

	public static final String COMPANY_INDUSTRY_CLEAN_QUEUE = "appcha:economy_industry_company_super_vip_task";

	/**
	 * 应用相同名称聚合
	 */
	public static final String SAME_NAME_AGGS = "appcha:same_name_aggs:";
	/**
	 * 应用相同名称聚合后应用数量
	 */
	public static final String SAME_NAME_AGGS_COUNT = "appcha:same_name_aggs_count";

	/**
	 * 计算企业历史下载量离线任务 存企业id
	 */
	public static final String STR_APPCHA_COMPANY_HISTORY_DOWNLOAD_TASK = "appcha:company_history_download_task";

	/**
	 * 计算企业历史下载量离线任务生产者锁
	 */
	public static final String STR_APPCHA_COMPANY_HISTORY_DOWNLOAD_TASK_LOCK = "appcha:company_history_download_task_lock";
}
