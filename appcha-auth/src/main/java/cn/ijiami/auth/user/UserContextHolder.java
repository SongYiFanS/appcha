package cn.ijiami.auth.user;

import java.util.Optional;

public class UserContextHolder {

    private final static ThreadLocal<UserContext> threadLocal = new InheritableThreadLocal<>();

    public static UserContext getUserContext() {
        return threadLocal.get();
    }

    public static String getTenantId() {
        return Optional.ofNullable(threadLocal.get()).orElse(new UserContext()).getTenantId();
    }

    public static Long getUserId() {
        return Optional.ofNullable(threadLocal.get()).orElse(new UserContext()).getUserId();
    }

    public static String getUserName() {
        return Optional.ofNullable(threadLocal.get()).orElse(new UserContext()).getUserName();
    }

    public static String getUserRole() {
        return Optional.ofNullable(threadLocal.get()).orElse(new UserContext()).getUserRole();
    }

    public static void setUserContext(final UserContext userContext) {
        threadLocal.set(userContext);
    }

    public static void remove() {
        threadLocal.remove();
    }

}
