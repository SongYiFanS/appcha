package cn.ijiami.pay.cron;

import cn.ijiami.common.enums.PayStatusEnum;
import cn.ijiami.framework.common.enums.HiddenEnum;
import cn.ijiami.pay.entity.PayOrder;
import cn.ijiami.pay.service.IPayOrderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author cyl
 * @title: CallbackRetryTimedJob
 * @projectName pay-parent
 * @description: TODO
 * @date 2023年5月22日 09:48:10
 */
@Slf4j
@Component
@EnableScheduling
public class CloseOrderJob {

    @Autowired
    private IPayOrderService iPayOrderService;

    @Scheduled(cron = "0 0 * * * ? ")
    public void closeOrderJob() {
        //查询订单
        //获取今天的日期
        LocalDateTime localDate = LocalDateTime.now();
        //通知状态
        LambdaQueryWrapper<PayOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PayOrder::getIsShow, HiddenEnum.SHOW.getValue());
        queryWrapper.eq(PayOrder::getPayStatus, PayStatusEnum.LOADING.getValue());
        queryWrapper.isNotNull(true, PayOrder::getPayQrCode);
        queryWrapper.lt(PayOrder::getUpdatedTime, localDate.plusMinutes(-118));
        List<PayOrder> payOrders = iPayOrderService.list(queryWrapper);
        log.info("查询出需要关闭的订单数：{}",payOrders.size());
        if (payOrders.size() == 0){
            return;
        }
        List<PayOrder> closeOrders = new ArrayList<>();
        payOrders.stream().forEach(payOrder -> {
            PayOrder order = new PayOrder();
            order.setId(payOrder.getId());
            order.setPayStatus(PayStatusEnum.CLOSE.getValue());
            closeOrders.add(order);
        });
        iPayOrderService.updateBatchById(closeOrders);
    }
}
