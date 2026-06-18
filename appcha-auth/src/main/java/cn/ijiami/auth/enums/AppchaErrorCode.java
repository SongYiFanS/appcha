package cn.ijiami.auth.enums;

public enum AppchaErrorCode {
    UNKNOWN(100001, "未知异常"),
    TOKEN_EXPIRED(100002, "token失效"),
    TOKEN_ILLEGAL(100003, "请重新登录"),
    SERVER_ERROR(100004, "系统异常"),
    INVALID(100005, "参数非法"),
    PASSWORD(100006, "密码错误"),
    FORBIDDEN(100007, "没有权限"),
    BUSINESS(100008, "业务异常"),
    PARTNER_CENTER_SERVER_ERROR(100009, "系统异常"),
    TOKEN_UPDATE(100010, "token更新失败"),
    JSON_ERROR(100011, "json异常"),
    W3_TOKEN(100012, "获取W3token失败");

    private int code;
    private String message;

    private AppchaErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return this.code;
    }

    public String getMessage() {
        return this.message;
    }
}
