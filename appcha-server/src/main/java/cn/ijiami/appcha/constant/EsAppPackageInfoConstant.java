package cn.ijiami.appcha.constant;

/**
 * @author zhaibo
 */
public interface EsAppPackageInfoConstant extends EsFieldConstant {

    String INDEX_NAME = "zy_masp_package_index";

    String TYPE = "_doc";

    String FIELD_APP_ID = "app_id";

    String FIELD_PACKAGE_ID = "package_id";

    String FIELD_PACKAGE_NAME = "package_name";

    String FIELD_NAME = "name";

    String FIELD_PACKAGE_MD5 = "package_md5";

    String FIELD_SIGN_MD5 = "sign_md5";

    String FIELD_SIGNATURE = "signature";

    String FIELD_LOGO_PATH = "logo_path";

    String FIELD_PACKAGE_PATH = "package_path";

    String FIELD_PACKAGE_SIZE = "package_size";

    String FIELD_APP_TYPE = "app_type";

    String FIELD_ACCOUNT_ORIGINAL_ID = "account_original_id";

    String FIELD_BUSSINESS_SUBJECT_ID = "bussiness_subject_id";

    String FIELD_BUSSINESS_SUBJECT_NAME = "bussiness_subject_name";

    String FIELD_CHECK_ACCORDING = "check_according";

    String FIELD_DETECTION_SCORE = "detection_score";

    String FIELD_DEVELOP_SUBJECT_ID = "develop_subject_id";

    String FIELD_DEVELOP_SUBJECT_NAME = "develop_subject_name";

    String FIELD_DOWNLOAD_TOTAL = "download_total";

    String FIELD_ENTER_WAY = "enter_way";

    String FIELD_ENTER_STATUS = "enter_status";

    String FIELD_APP_VERSION = "app_version";

    String FIELD_SUB_VERSION = "sub_version";

    String FIELD_HIGH_RISK_COUNT = "high_risk_count";

    String FIELD_HIGH_SENSITIVE_AUTH_COUNT = "high_sensitive_auth_count";

    String FIELD_MIDDLE_RISK_COUNT = "middle_risk_count";

    String FIELD_MIDDLE_SENSITIVE_AUTH_COUNT = "middle_sensitive_auth_count";

    String FIELD_LOW_RISK_COUNT = "low_risk_count";

    String FIELD_LOW_SENSITIVE_AUTH_COUNT = "low_sensitive_auth_count";

    String FIELD_DESCRIPTION = "description";

    String FIELD_INTRODUCTION = "introduction";

    String FIELD_IS_EVIL = "is_evil";

    String FIELD_IS_HIGH_BUG = "is_high_bug";

    String FIELD_IS_HIGH_SENSITIVE_AUTH = "is_high_sensitive_auth";

    String FIELD_IS_ILLEGAL = "is_illegal";

    String FIELD_IS_PRIVACY_RISK = "is_privacy_risk";

    String FIELD_IS_REINFORCE = "is_reinforce";

    String FIELD_IS_OUTSIDE_TRANSMISSION = "is_outside_transmission";

    String FIELD_IS_LATEST_VERSION = "is_latest_version";

    String FIELD_OVER_ABUSE_AUTH = "over_abuse_auth";

    String FIELD_OVER_STATEMENT_AUTH = "over_statement_auth";

    String FIELD_REINFORCE_INFO = "reinforce_info";

    String FIELD_SDK_TYPE = "sdk_type";

    String FIELD_DATA_SOURCE = "data_source";

    String FIELD_SDK_COUNT = "sdk_count";

    String FIELD_SDK_HIGH_COUNT = "sdk_high_count";

    String FIELD_AREA_NAME = "area_name";

    String FIELD_AREA_LIST = "area_list";

    String FIELD_DOWNLOAD_URL = "download_url";

    String FIELD_UPLOAD_FILE_NAME = "upload_file_name";

    String FIELD_BUG_LIST = "bug_list";

    String FIELD_CHANNEL_NAME = "channel_name";

    String FIELD_CHANNEL_LIST = "channel_list";

    String FIELD_CHANNEL_COUNT = "channel_count";

    String FIELD_EVIL_LIST = "evil_list";

    String FIELD_FUNCTION_CATEGORY_NAME = "function_category_name";

    String FIELD_FUNCTION_CATEGORY_LIST = "function_category_list";

    String FIELD_INDUSTRY_NAME = "industry_name";

    String FIELD_INDUSTRY_LIST = "industry_list";

    String FIELD_COMPANY_INFO_LIST = "company_info_list";

    String FIELD_INDUSTRY_INFO_LIST = "industry_info_list";

    String FIELD_FUNCTION_INFO_LIST = "function_info_list";

    String FIELD_AREA_INFO_LIST = "area_info_list";

    String FIELD_PRIVACY_AUTH_LIST = "privacy_auth_list";

    String FIELD_SDK_LIST = "sdk_list";

    String FIELD_DAY = "day";

    String FIELD_MONTH = "month";

    String FIELD_WEEK = "week";

    String FIELD_CREATE_TIME = "create_time";

    String FIELD_MODIFY_TIME = "modify_time";

    String FIELD_DETECT_TIME = "detect_time";

    String FIELD_PUBLISH_TIME = "publish_time";

    String FIELD_COLLECT_TIME = "collect_time";

    String FIELD_PRIVACY_DETECT_TIME = "privacy_detect_time";

    String FIELD_CERT_LIST = "cert_list";

    String FIELD_LOGIC_DELETE = "logic_delete";

    String FIELD_TENANT_NAME = "tenant_name";

    String FIELD_APPROVE_STATUS = "approve_status";

    String FIELD_ENTRY_STATUS = "entry_status";

    String FIELD_CREATE_USER_ID = "create_user_id";

    String FIELD_CREATE_USER_LOGINNAME = "create_user_loginname";

    String FIELD_MODIFY_USER_ID = "modify_user_id";

    String FIELD_MODIFY_USER_LOGINNAME = "modify_user_loginname";

    String FIELD_TENANT_ID = "tenant_id";

    String FIELD_OFFICIAL_WEBSITE = "official_website";

    String FIELD_MIN_SDK_VERSION = "min_sdk_version";

    String FIELD_TARGET_SDK_VERSION = "target_sdk_version";

    String FIELD_COMPILED_SDK_VERSION = "compiled_sdk_version";

    String FIELD_IS_CHARGE = "is_charge";

    String FIELD_SYSTEM_TYPE = "system_type";

    String FIELD_FILE_PATH = "file_path";

    String FIELD_AUTH_NAME = "auth_name";

    String FIELD_APP_NAME = "app_name";

    String FIELD_APP_LOGO = "app_logo";

    String FIELD_GENUINE_LOGO = "genuine_logo";

    String FIELD_ILLEGAL_LOGO = "illegal_logo";

    String FIELD_PRIVACY_RISK_TYPE = "privacy_risk_type";

    String FIELD_PRIVACY_RISK_COUNT = "privacy_risk_count";

    String PRIVACY_RISK_164_TYPE = "privacy_risk_164_type";

    String PRIVACY_RISK_164_COUNT = "privacy_risk_164_count";

    String PRIVACY_RISK_191_TYPE = "privacy_risk_191_type";

    String PRIVACY_RISK_191_COUNT = "privacy_risk_191_count";

    String FIELD_PRIVACY_PERSONAL_INFO_LIST = "privacy_personal_info_list";

    String PRIVACY_INFILTRATION_UPLOAD_COUNT = "privacy_infiltration_upload_count";

    String PRIVACY_NOT_STANDARD_COUNT = "not_standard_count";

    String HIGH_INFILTRATION_RISK_COUNT = "high_infiltration_risk_count";

    String FIELD_CERT_MD5 = "cert_md5";

    String FIELD_FILE_INDEX = "file_index";

    String FIELD_SHOOTING_COUNT = "shooting_count";

    String FIELD_DETECTION_TYPE = "detection_type";

    String FIELD_DETECTION_TIME = "detection_time";

    String FIELD_DETECTION_TAG = "detection_tag";

    String FIELD_USE_TIME = "use_time";

    String FIELD_DETECTION_LIST = "detection_list";

    String FIELD_RECT_LIST = "rect_list";

    String IS_OFF_SHELF = "is_off_shelf";

    String MANIFEST_ACTIVITY ="manifest_activity";

    String MANIFEST_RECEIVER ="manifest_receiver";

    String MANIFEST_PROVIDER ="manifest_provider";

    String MANIFEST_SERVICE ="manifest_service";

    String CERT_SUBJECT ="cert_subject";

    String CERT_ISSUER ="cert_issuer";

    String CERT_SHA1 ="cert_sha1";

    String CERT_SHA256 ="cert_sha256";

    String CERT_SERIAL_NUMBER ="cert_serial_number";

    String CERT_PUBLIC_ALGORITHM ="cert_public_algorithm";

    String CERT_ALGORITHM ="cert_algorithm";

    String CERT_ALGORITHM_OID ="cert_algorithm_OID";

    String CERT_VERSION ="cert_version";

    String CERT_VALID_DATE_BEGIN ="cert_valid_date_begin";

    String CERT_VALID_DATE_END ="cert_valid_date_end";

    String DEX_CLASS_NAME_PATH = "dex_class_name_path";

    String ATOMIC_PACKAGE_NAME_PATH = "atomic_package_name_path";

    String INNER_FILE_NAME_PATH = "inner_file_name_path";

    String ATOMIC_URL_LIST = "url_list";

    String ATOMIC_IP_LIST = "ip_list";

    String ATOMIC_DOMAIN_LIST = "domain_list";

    String ATOMIC_PHONE_LIST = "phone_list";

    String ATOMIC_EMAIL_LIST = "email_list";

    String ARSC_STRING_PATH = "arsc_string_path";

    String MANIFEST_USES_PERMISSION = "manifest_uses_permission";

    String PACKAGE_LANGUAGE = "package_language";
}
