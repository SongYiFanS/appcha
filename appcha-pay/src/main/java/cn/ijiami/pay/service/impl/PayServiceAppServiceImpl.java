package cn.ijiami.pay.service.impl;

import cn.ijiami.framework.common.enums.HiddenEnum;
import cn.ijiami.pay.entity.PayServiceApp;
import cn.ijiami.pay.mapper.PayServiceAppMapper;
import cn.ijiami.pay.service.IPayServiceAppService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author cyl
 * @since 2023-04-07
 */
@Service
public class PayServiceAppServiceImpl extends ServiceImpl<PayServiceAppMapper, PayServiceApp> implements IPayServiceAppService {

    @Override
    public PayServiceApp getServiceAppByClientId(String clientId) {
        LambdaQueryWrapper<PayServiceApp> appQuery = new LambdaQueryWrapper<>();
        appQuery.eq(PayServiceApp::getClientId,clientId);
        appQuery.eq(PayServiceApp::getIsShow, HiddenEnum.SHOW.getValue());
        PayServiceApp serviceApp = getOne(appQuery);
        return serviceApp;
    }
}
