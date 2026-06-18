package cn.ijiami.user.util;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BeanUtil extends BeanUtils {

    /**
     * @Description <p>获取到对象中属性为null的属性名</P>
     * @param source 要拷贝的对象
     * @param ignoreEmptyList 是否忽略空列表,忽略后size为0的空列表属性则不加入到属性名数组中
     * @param ignoreEmptyString 是否忽略空字符串，忽略后""字符串属性则不加入到属性名数组中
     * @return
     */
    public static String[] getNullPropertyNames(Object source, boolean ignoreEmptyList, boolean ignoreEmptyString) {
        final BeanWrapper src = new BeanWrapperImpl(source);
        java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();

        Set<String> emptyNames = new HashSet<String>();
        for (java.beans.PropertyDescriptor pd : pds) {
            Object srcValue = src.getPropertyValue(pd.getName());
            if (srcValue == null) {
                emptyNames.add(pd.getName());
            }else if (!ignoreEmptyList && srcValue instanceof List) {
                List<Object> list = (List<Object>)(srcValue);
                if (list.size() == 0) {
                    emptyNames.add(pd.getName());
                }
            }else if (!ignoreEmptyString && srcValue instanceof String) {
                if (((String) srcValue).length() == 0) {
                    emptyNames.add(pd.getName());
                }
            }
        }
        if (emptyNames.size() == 0) {
            return null;
        }
        String[] result = new String[emptyNames.size()];
        return emptyNames.toArray(result);
    }

    /**
     * @Description <p> 拷贝非空对象属性值，空列表和空字符值也会被复制 </P>
     * @param source 源对象
     * @param target 目标对象
     */
    public static void copyPropertiesIgnoreNull(Object source, Object target) {
        BeanUtils.copyProperties(source, target, getNullPropertyNames(source, true, true));
    }

    /**
     * @Description <p> 拷贝非空对象属性值 </P>
     * @param source 源对象
     * @param target 目标对象
     * @param emptyListCopy 是否拷贝空列表
     * @param emptyStringCopy 是否拷贝空字符串
     */
    public static void copyPropertiesIgnoreNull(Object source, Object target, boolean emptyListCopy, boolean emptyStringCopy) {
        BeanUtils.copyProperties(source, target, getNullPropertyNames(source, emptyListCopy, emptyStringCopy));
    }
}
