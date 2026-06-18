package cn.ijiami.appcha.constant;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author syf
 * @date 2025-10-11 14:22
 */

@Component
public class EsInfoConstant implements InitializingBean {

    @Value("${es.index.companyLife}")
    private String companyLifeIndex;

    @Value("${es.index.appLife}")
    private String appLifeIndex;

    public static String FILED_COMPANY_LIFE_INDEX;
    public static String FILED_APP_LIFE_INDEX;

    @Override
    public void afterPropertiesSet() {
        FILED_COMPANY_LIFE_INDEX = companyLifeIndex;
        FILED_APP_LIFE_INDEX = appLifeIndex;
    }

}
