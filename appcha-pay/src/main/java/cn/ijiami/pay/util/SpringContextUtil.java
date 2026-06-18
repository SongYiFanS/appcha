package cn.ijiami.pay.util;

import org.springframework.context.ApplicationContext;

/**
 * @author cyl
 * @title: SpringContextUtil
 * @projectName
 * @description: TODO
 * @date 2023年3月21日 19:19:25
 */
public class SpringContextUtil{


    private static ApplicationContext applicationContext;

    private SpringContextUtil(){}

    /**
    　* @description: 启动初始化容器上下文对象{@link}
    　* @param ${tags} 
    　* @author cyl
    　* @date 2023年3月22日 11:26:25
    */
    public static void init(ApplicationContext context){
        applicationContext = context;
    }

    public static ApplicationContext getApplicationContext() {
        return applicationContext;
    }

    public static Object getBean(String name){
        return getApplicationContext().getBean(name);
    }

    public static <T> T getBean(Class<T> clazz){
        return getApplicationContext().getBean(clazz);
    }

    public static <T> T getBean(String name,Class<T> clazz){
        return getApplicationContext().getBean(name, clazz);
    }
}
