package cn.ijiami.pay.strategy.enums;

import cn.ijiami.common.enums.PaySdkTypeEnum;
import cn.ijiami.common.enums.PayTypeEnum;
import cn.ijiami.framework.common.exception.IjiamiRuntimeException;
import lombok.Getter;

/**
 * @author cyl
 * @title: PayStrategyEnum
 * @projectName
 * @description: TODO
 * @date 2023年3月22日 11:26:48
 */
@Getter
public enum PayStrategyEnum {
    /**
     * 支付宝
     */
    ALI("alipay"),

    /**
     * 微信
     */
    WX("wxpay"),

    ;

    private String strategy;

    PayStrategyEnum(String strategy){
        this.strategy = strategy;
    }

    /**
    　* @description: 获取策略
    　* @param ${tags} 
    　* @author cyl
    　* @date 2023年3月22日 11:26:57
    */
    public static String getStrategyByPayType(Integer sdkType, Integer payType){
        String strategy = null;

        switch (PaySdkTypeEnum.getItem(sdkType)){
            case OFFICIAL:
                if (PayTypeEnum.ALIPAY.getValue() == payType || PayTypeEnum.APPALIPAY.getValue() == payType){
                    strategy = PayStrategyEnum.ALI.getStrategy();
                }else if (PayTypeEnum.WXPAY.getValue() == payType || PayTypeEnum.APPWXPAY.getValue() == payType){
                    strategy = PayStrategyEnum.WX.getStrategy();
                }
                break;
            default:
                break;
        }
        if (strategy != null){
            return strategy;
        }else {
            throw new IjiamiRuntimeException("获取支付策略失败");
        }
    }
}


