package cn.ijiami.appcha.constant;

import com.google.common.collect.Sets;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * 项目名称：armp
 * 类 名 称：StrConstant
 * 类 描 述：TODO
 * @date：2023/6/29
 * @author：zhaibo
 */
public class StrConstant {

    public static final String STR_EQUAL = "=";
    public static final String STR_POUND = "#";
    public static final String STR_MSIE = "MSIE";
    public static final String STR_TRIDENT = "TRIDENT";
    public static final String STR_EDGE = "EDGE";
    public static final String L_BRACKET_EN = "(";
    public static final String L_BRACKET_CH = "（";
    public static final String R_BRACKET_EN = ")";
    public static final String R_BRACKET_CH = "）";



    private StrConstant() {
    }
    
    public static String commaCh = "，";
    public static String commaEn = ",";

	public static String apkSource = "apkSource";
	
	public static String success = "success";

    public static final String STR_POINT = ".";
    public static final String STR_SLASH = "\\";
    public static final String STR_SLASH_2 = "/";
    public static final String STR_000Z = ".000Z";
    public static final String STR_BRACE_LEFT = "{";
    public static final String STR_WWW = "www.";
    public static final String STR_HTTP = "http";
    public static final String STR_HTTPS = "https";

    public static final String STR_ANDROID = "android";
    public static final String STR_ANDROID_PNG = "android.png";
    public static final String STR_IOS_PNG = "ios.png";
    public static final String STR_IOS = "ios";
    public static final String STR_APPS = "apps";
    public static final String STR_APP = "app";
    public static final String STR_DEFAULT = "default";
    public static final String STR_GROUP = "group";

    public static final String STR_SUFFIX_PNG = "png";
    public static final String STR_SUFFIX_JPG = "jpg";
    public static final String STR_SUFFIX_JPEG = "jpeg";
    public static final String STR_SUFFIX_APK = "apk";
    public static final String STR_SUFFIX_IPA = "ipa";

    public static final String STR_SUFFIX_TXT = "txt";
    public static final String STR_SUFFIX_ZIP = "zip";
    public static final String STR_SUFFIX_RAR = "rar";
    public static final String STR_SUFFIX_AAR = "aar";
    public static final String STR_SUFFIX_BIN = "bin";
    public static final String STR_SUFFIX_JAR = "jar";
    public static final String STR_SUFFIX_A = "a";
    
    public static final String STR_T = "T";

    public static final String OS = "os";
    public static final String STR_KEY = "os.name";
    public static final String STR_DOWS = "dows";
    public static final String WEBAPP = "webapp";

    public static final Integer HIGT_LOOPHOLE = 3;
    public static final Integer MIDDLE_LOOPHOLE = 2;
    public static final Integer LOW_LOOPHOLE = 1;
    public static final  String ANDROID = "1";
    public static final  String IOS = "2";
    public static final  String OFFICIAL_ACCOUNT = "3";
    public static final  String APPLET = "4";

    public static final String SUCCESS_TAG = "200";
    public static final String STR_ASC = "ASC";
    public static final String STR_DESC = "DESC";
    public static final String STR_CNVD = "cnvd";
    public static final String STR_CNNVD = "cnnvd";
    public static final String STR_CVE = "cve";
    public static final String STR_HIGH = "高";
    public static final String STR_LOW = "低";
    public static final String STR_MIDDLE = "中";
    
    public static final String ES_DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";


    public static final String DATABASE = "database";
    
    public static final String AGGSNAME = "group2";
    public static final String STR_SUSPECTED_SDK_CN = "疑似SDK";
    public static final String STR_EXIST_BULLETIN = "有通报记录";
    public static final String STR_NOT_EXIST_BULLETIN = "无通报记录";
    public static final String STR_EXIST_COUNTERFEIT = "存在仿冒";
    public static final String STR_EXIST_PIRACY = "存在盗版";
    public static final String STR_EXIST_SIGNUSURP = "存在盗用";
    public static final String STR_NOT_FOUND = "未发现";
    
    /**
     * 主流渠道id：华为、小米、vivo、oppo、魅族、应用宝、百度、360、豌豆荚
     */
    public static List<String> AUTH_CHANNEL_ID_LIST = Arrays.asList("36","63","4","647","65","60","26","1","14","355","3");

    public static Set<String> AUTH_CHANNEL_ID_SET = Sets.newHashSet("36","63","4","647","65","60","26","1","14","355","3");
    
}
