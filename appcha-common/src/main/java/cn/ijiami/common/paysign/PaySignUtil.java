package cn.ijiami.common.paysign;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author cyl
 * @title: PaySignUtil
 * @projectName
 * @description: 支付签名工具类
 * @date 2023年3月31日 17:06:40
 */
public class PaySignUtil {

    /**
     　* @description: 创建签名参数（map key字典排序）
     　* @param params
     　* @author cyl
     　* @date 2023年3月31日 17:06:45
     */
    public static String createParamsString(Map<String, Object> params){
        List<String> keys = new ArrayList(params.keySet());
        Collections.sort(keys);
        StringBuilder sb = new StringBuilder();
        keys.forEach(k->{
            String v = params.get(k) == null ? "" : params.get(k).toString();
            sb.append(k).append("=").append(v).append("&");
        });
        String paramsStr = sb.toString();
        return paramsStr.substring(0, paramsStr.length()-1);
    }

    /**
     　* @description: 创建签名
     　* @param params：待签名参数
     * @param secretKey：签名密钥
    　* @author cyl
    　* @date 2023年3月31日 17:06:51
     */
    public static String createHexStingSign(Map<String, Object> params, String secretKey) {
        String paramsStr = createParamsString(params);
        return getHexSting(MD5.GetMD5Code(paramsStr + secretKey));
    }

    /**
     　* @description: 校验签名
     　* @param params：待签参数（包含sign参数）
     * @param secretKey：签名密钥
    　* @author cyl
    　* @date 2023年3月31日 17:06:56
     */
    public static Boolean verifyHexStingSign(Map<String, Object> params, String secretKey){
        boolean result = false;
        if (params.containsKey("sign")) {
            //参数中签名
            String paramsSign = params.get("sign").toString();
            params.remove("sign");

            //计算参数串签名
            String sign = createHexStingSign(params, secretKey);
            if (paramsSign.equals(sign)) {
                result = true;
            }
        }
        return result;
    }

    /**
     　* @description: 字符串无符号整数参数所表示的值以十六进制
     　* @param ${tags}
     　* @author cyl
     　* @date 2023年3月31日 17:07:02
     */
    private static String getHexSting(String str) {
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < str.length(); ++i) {
            sb.append(Integer.toHexString(str.charAt(i)));
        }
        return sb.toString();
    }
}
