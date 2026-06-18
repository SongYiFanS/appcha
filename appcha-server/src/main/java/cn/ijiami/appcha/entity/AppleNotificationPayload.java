package cn.ijiami.appcha.entity;

import lombok.Data;

@Data
public class AppleNotificationPayload {

    private String notificationType;
    private String subtype;
    private NotificationData data;
    private String notificationUUID;
    private String version;
    private Long signedDate;

    public String getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }

    public String getSubtype() {
        return subtype;
    }

    public void setSubtype(String subtype) {
        this.subtype = subtype;
    }

    public String getNotificationUUID() {
        return notificationUUID;
    }

    public void setNotificationUUID(String notificationUUID) {
        this.notificationUUID = notificationUUID;
    }

    public NotificationData getData() {
        return data;
    }

    public void setData(NotificationData data) {
        this.data = data;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Long getSignedDate() {
        return signedDate;
    }

    public void setSignedDate(Long signedDate) {
        this.signedDate = signedDate;
    }

    public static class NotificationData {
        private Long appAppleId;
        private String bundleId;
        private String environment;
        private String bundleVersion;
        private String signedTransactionInfo;

        public Long getAppAppleId() {
            return appAppleId;
        }

        public void setAppAppleId(Long appAppleId) {
            this.appAppleId = appAppleId;
        }

        public String getBundleId() {
            return bundleId;
        }

        public void setBundleId(String bundleId) {
            this.bundleId = bundleId;
        }

        public String getEnvironment() {
            return environment;
        }

        public void setEnvironment(String environment) {
            this.environment = environment;
        }

        public String getBundleVersion() {
            return bundleVersion;
        }

        public void setBundleVersion(String bundleVersion) {
            this.bundleVersion = bundleVersion;
        }

        public String getSignedTransactionInfo() {
            return signedTransactionInfo;
        }

        public void setSignedTransactionInfo(String signedTransactionInfo) {
            this.signedTransactionInfo = signedTransactionInfo;
        }
    }
}
