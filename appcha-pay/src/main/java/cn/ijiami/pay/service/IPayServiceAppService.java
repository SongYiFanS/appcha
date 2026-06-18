package cn.ijiami.pay.service;

import cn.ijiami.pay.entity.PayServiceApp;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author cyl
 * @since 2023-04-07
 */
public interface IPayServiceAppService extends IService<PayServiceApp> {

    /**
     * 根据clientId查找对象
     * @param clientId
     * @return
     */
    PayServiceApp getServiceAppByClientId(String clientId);
}
