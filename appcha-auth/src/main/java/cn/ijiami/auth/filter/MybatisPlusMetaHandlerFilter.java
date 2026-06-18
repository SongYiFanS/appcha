package cn.ijiami.auth.filter;

import cn.ijiami.auth.user.UserContextHolder;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
public class MybatisPlusMetaHandlerFilter implements MetaObjectHandler {
    private static final Logger log = LogManager.getLogger(MybatisPlusMetaHandlerFilter.class);

    public MybatisPlusMetaHandlerFilter() {
    }

    public void insertFill(MetaObject metaObject) {
        try {
            LocalDateTime currentDate = LocalDateTime.now(ZoneId.of("Asia/Shanghai"));
            Object createdTime = this.getFieldValByName("createdTime", metaObject);
            if (null == createdTime) {
                this.setFieldValByName("createdTime", currentDate, metaObject);
            }

            Object updatedTime = this.getFieldValByName("updatedTime", metaObject);
            if (null == updatedTime) {
                this.setFieldValByName("updatedTime", currentDate, metaObject);
            }

            Object createdBy = this.getFieldValByName("createdBy", metaObject);
            if (null == createdBy) {
                this.setFieldValByName("createdBy", UserContextHolder.getUserId(), metaObject);
            }

            this.getFieldValByName("updatedBy", metaObject);
            if (null == updatedTime) {
                this.setFieldValByName("updatedBy", UserContextHolder.getUserId(), metaObject);
            }

            this.setFieldValByName("tenantId", UserContextHolder.getTenantId(), metaObject);
        } catch (Exception var7) {
            log.warn("insertFill is error", var7);
        }

    }

    public void updateFill(MetaObject metaObject) {
        LocalDateTime currentDate = LocalDateTime.now(ZoneId.of("Asia/Shanghai"));
        this.setFieldValByName("updatedTime", currentDate, metaObject);

        try {
            this.setFieldValByName("updatedBy", UserContextHolder.getUserId(), metaObject);
        } catch (Exception var4) {
            log.warn("updateFill is error", var4);
        }

    }
}
