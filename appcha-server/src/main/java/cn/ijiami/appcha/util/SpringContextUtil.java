package cn.ijiami.appcha.util;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class SpringContextUtil implements ApplicationContextAware {

    private static ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }

    // 根据类型获取Bean
    public static <T> T getBean(Class<T> clazz) {
        return context.getBean(clazz);
    }

    // 根据名称获取Bean
    public static Object getBean(String name) {
        return context.getBean(name);
    }

    // 手动发布事件
    public static void publishEvent(Object event) {
        context.publishEvent(event);
    }
}
