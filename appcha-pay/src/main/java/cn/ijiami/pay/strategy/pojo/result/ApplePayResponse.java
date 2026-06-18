package cn.ijiami.pay.strategy.pojo.result;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ApplePayResponse {
    private int status;  // 响应状态码
    private String environment;  // 环境(沙盒/生产)
    private Receipt receipt;  // 收据信息
    private String latestReceipt;  // 最新收据(Base64编码)
    private List<LatestReceiptInfo> latestReceiptInfo;  // 最新收据信息列表
    private PendingRenewalInfo[] pendingRenewalInfo;  // 待续订信息
    private boolean isRetryable;  // 是否可重试
    private String rawResponse;  // 原始响应数据

    // 收据内部类
    @Data
    public static class Receipt {
        private String receiptType;  // 收据类型
        private long adamId;  // Apple ID
        private long appItemId;  // 应用项目ID
        private String bundleId;  // 应用包ID
        private String applicationVersion;  // 应用版本
        private long downloadId;  // 下载ID
        private String originalApplicationVersion;  // 原始应用版本
        private Date receiptCreationDate;  // 收据创建日期
        private Long receiptCreationDateMs;  // 收据创建日期(毫秒)
        private Date receiptCreationDatePst;  // 收据创建日期(PST时区)
        private Date requestDate;  // 请求日期
        private Long requestDateMs;  // 请求日期(毫秒)
        private Date requestDatePst;  // 请求日期(PST时区)
        private InApp[] inApp;  // 应用内购买项目列表
    }

    // 应用内购买项目内部类
    @Data
    public static class InApp {
        private int quantity;  // 数量
        private String productId;  // 产品ID
        private String transactionId;  // 交易ID
        private String originalTransactionId;  // 原始交易ID
        private Date purchaseDate;  // 购买日期
        private Long purchaseDateMs;  // 购买日期(毫秒)
        private Date purchaseDatePst;  // 购买日期(PST时区)
        private Date originalPurchaseDate;  // 原始购买日期
        private Long originalPurchaseDateMs;  // 原始购买日期(毫秒)
        private Date originalPurchaseDatePst;  // 原始购买日期(PST时区)
        private Date expiresDate;  // 过期日期
        private Long expiresDateMs;  // 过期日期(毫秒)
        private Date expiresDatePst;  // 过期日期(PST时区)
        private String webOrderLineItemId;  // 网页订单行项目ID
        private boolean isTrialPeriod;  // 是否试用期
        private boolean isInIntroOfferPeriod;  // 是否在介绍优惠期内
        private String cancellationDate;  // 取消日期
        private String cancellationReason;  // 取消原因
    }

    // 最新收据信息内部类
    public static class LatestReceiptInfo {
        // 字段与InApp类基本相同
    }

    // 待续订信息内部类
    @Data
    public static class PendingRenewalInfo {
        private String autoRenewProductId;  // 自动续订产品ID
        private String originalTransactionId;  // 原始交易ID
        private String productId;  // 产品ID
        private String autoRenewStatus;  // 自动续订状态
        private String expirationIntent;  // 过期意图
        private String isInBillingRetryPeriod;  // 是否在计费重试期
    }

}
