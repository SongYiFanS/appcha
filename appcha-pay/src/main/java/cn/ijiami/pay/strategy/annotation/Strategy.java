package cn.ijiami.pay.strategy.annotation;

import java.lang.annotation.*;

/**
 * @description: 策略类型
 * @author: cyl
 * @create: 2023年3月21日 19:05:05
 **/
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface Strategy {

    String value();
}
