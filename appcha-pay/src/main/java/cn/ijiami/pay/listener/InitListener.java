package cn.ijiami.pay.listener;

import cn.ijiami.pay.util.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月22日 10:53:36
 */
@Slf4j
@Component
public class InitListener implements ApplicationListener<ContextRefreshedEvent> {

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
//        if (event.getApplicationContext().getParent() == null){
            ApplicationContext applicationContext = event.getApplicationContext();
            log.info("容器初始化进行容器上下文工具类设置...");
            SpringContextUtil.init(applicationContext);
//        }
    }
}
