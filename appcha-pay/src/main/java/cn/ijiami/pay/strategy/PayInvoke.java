package cn.ijiami.pay.strategy;

import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.framework.common.exception.IjiamiRuntimeException;
import cn.ijiami.pay.dto.PayParamDTO;
import cn.ijiami.pay.strategy.enums.PayStrategyEnum;
import cn.ijiami.pay.util.CamelUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Optional;

/**
 * @author cyl
 * @title: PayInvoke
 * @projectName
 * @description 支付入口
 * @date 2023年3月22日 11:26:16
 */
@Slf4j
public class PayInvoke {

    /**
    　* @description: 通道统一支付能力入口
    　* @param ${tags}
    　* @author cyl
    　* @date 2023年3月21日 19:03:21
    */
    public static <T, E> E invoke(PayParamDTO<T> payParamDTO){
        log.info("invoke params==>{}", JSON.toJSONString(payParamDTO));
        if(payParamDTO == null){
            throw new AppchaCustomException("参数错误! 支付通道不能为空");
        }
        if(payParamDTO.getData() == null){
            throw new AppchaCustomException("参数错误! data:属性不能为空");
        }

        //支付方式
        String payWay = PayStrategyEnum.getStrategyByPayType(payParamDTO.getSdkType(), payParamDTO.getPayType());
        AbstractPayWay t = PayStrategyContext.getInstance(AbstractPayWay.class, payWay);
        String methodName = CamelUtil.underToCamel(payParamDTO.getPayMethod());
        Optional<Method> method = Arrays.stream(t.getClass().getMethods()).filter(m -> m.getName().equals(methodName)).findAny();
        if (!method.isPresent()) {
            log.info("pay way call method error, params info==>{}", JSON.toJSONString(payParamDTO));
            throw new IjiamiRuntimeException("支付类型转化错误");
        }
        long start = System.currentTimeMillis();
        try {
            Object obj = method.get().invoke(t, payParamDTO);
            long end = System.currentTimeMillis();
            log.info("payInvoke:{}-{},请求耗时:{} ms", payParamDTO.getSdkType(), payParamDTO.getPayType(), (end - start));
            return (E)obj;
        }catch (InvocationTargetException e) {
            log.error("pay way call error 01, params info==>{}", JSON.toJSONString(payParamDTO), e);
            throw new IjiamiRuntimeException(e.getMessage());
        }catch (Exception e){
            log.error("pay way call error 02, params info==>{}", JSON.toJSONString(payParamDTO), e);
            throw new IjiamiRuntimeException(e.getMessage());
        }
    }
}
