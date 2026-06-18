package cn.ijiami.pay.strategy;

import cn.ijiami.pay.strategy.annotation.Strategy;
import cn.ijiami.pay.util.ClassScaner;
import cn.ijiami.pay.util.SpringContextUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author cyl
 * @title: PayStrategyContext
 * @projectName
 * @description: 支付策略上下文
 * @date 2023年3月21日 19:18:21
 */
@Component
@Slf4j
public class PayStrategyContext {

    private static final Map<Class, Map<String, Class>> instanceMap = new ConcurrentHashMap<>(16);

    public PayStrategyContext(){
        Map<Class, Map<String, Class>> handlerMap = new ConcurrentHashMap<>(16);
        ClassScaner.scan("cn.ijiami.pay.strategy", Strategy.class).stream().forEach(clazz -> {
            Strategy strategy = (Strategy) clazz.getAnnotation(Strategy.class);
            String value = strategy.value();

            Class superClass = clazz.getSuperclass();
            while (superClass!=null){
                Class nextSuperClass= superClass.getSuperclass();
                if (nextSuperClass == Object.class) {
                    if (!handlerMap.containsKey(superClass)) {
                        Map<String, Class> map = new HashMap<>(5);
                        map.put(value, clazz);
                        handlerMap.put(superClass, map);
                    } else {
                        handlerMap.get(superClass).put(value, clazz);
                    }
                    break;
                }
                superClass= nextSuperClass;
            }
        });
        instanceMap.putAll(handlerMap);
        log.info("instanceMap:"+JSONObject.toJSONString(instanceMap));
    }

    /**
    　* @description: 获取实例对象
    　* @param ${tags} 
    　* @author cyl
    　* @date 2023年3月22日 11:26:40
    */
    public static  <T> T getInstance(Class<T> c, String type) {
        try {
            return (T) SpringContextUtil.getBean(instanceMap.get(c).get(type));
        } catch (Exception e) {
            throw new RuntimeException("获取策略异常",e);
        }
    }
}
