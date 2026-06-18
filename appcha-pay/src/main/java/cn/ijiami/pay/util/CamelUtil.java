package cn.ijiami.pay.util;

import cn.ijiami.pay.strategy.annotation.Strategy;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: cyl
 * @create: 2023年4月6日 18:18:46
 **/
@Slf4j
public class CamelUtil {

    /**
    * @Description: 驼峰转.
    *
    * @Param c:
    * @return:
    */
    public static String camelToUnder(String c) {
        return c.replaceAll("([a-z])([A-Z])", "$1.$2").toLowerCase();
    }

    /**
     * @Description: .转驼峰
     *
     * @Param c:
     * @return:
     */
    public static String underToCamel(String str) {
        str = str.toLowerCase().replace(".", "-");
        AtomicInteger index = new AtomicInteger(0);
        return Arrays.stream(str.split("-")).map(s -> {
                    if (index.get() == 0) {
                        index.getAndIncrement();
                        return s;
                    } else {
                        return s.substring(0, 1).toUpperCase() + s.substring(1);
                    }
                }
        ).collect(Collectors.joining());
    }

    public static void main(String[] args) {
        ClassScaner.scan("cn.ijiami.pay.strategy.handle", Strategy.class).stream().forEach(clas->{
            Arrays.stream(clas.getDeclaredMethods()).forEach(method -> {
                log.info("接口:{},方法:{},驼峰:{}",clas.getSimpleName(),method.getName(),camelToUnder(method.getName()));
            });
        });
    }

}
