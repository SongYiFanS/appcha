package cn.ijiami.appcha.writer;

import com.baomidou.mybatisplus.annotation.TableField;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
public class CachedClassFields {

    private static final Map<Class<?>, List<Field>> FIELD_CACHE = new WeakHashMap<>();

    /**
     * 反射获取类的属性
     * @param clazz
     * @return
     */
    public List<Field> getCachedFields(Class<?> clazz) {
        return FIELD_CACHE.computeIfAbsent(clazz, k -> {
            List<Field> fields = new ArrayList<>();
            for (Field field : clazz.getDeclaredFields()) {
                field.setAccessible(true);
                fields.add(field);
            }
            return Collections.unmodifiableList(fields);
        });
    }

    /**
     * 获取属性列名
     * @param field
     * @return
     */
    public String resolveColumnName(Field field) {
        // 1. 检查是否有自定义列名注解
        if (field.isAnnotationPresent(TableField.class)) {
            TableField columnAnnotation = field.getAnnotation(TableField.class);
            if (!columnAnnotation.value().isEmpty()) {
                return columnAnnotation.value(); // 优先使用注解指定的列名
            }
        }
        // 2. 默认驼峰转下划线
        return null;
    }

    /**
     * 驼峰命名转下划线命名工具方法
     * @param camelStr
     * @return
     */
    public String camelCaseToSnakeCase(String camelStr) {
        if (camelStr == null || camelStr.isEmpty()) {
            return camelStr;
        }
        return camelStr.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }


    /**
     * 类型转化
     * @param value
     * @return
     */
    public Object convertType(Object value) {
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } else if (value instanceof Enum) {
            return ((Enum<?>) value).name();
        }
        return value;
    }
}
