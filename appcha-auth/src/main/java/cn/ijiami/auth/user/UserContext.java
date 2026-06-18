package cn.ijiami.auth.user;

import lombok.Data;

/**
 * 用户上下文
 */
@Data
public class UserContext {
    /**
     * 用户id
     */
    private Long userId;

    /**
     * 租户id
     */
    private String tenantId;

    /**
     * 用户名
     */
    private String userName;

    /**
     * token信息
     */
    private String token;

    /**
     * 角色信息
     */
    private String userRole;
}
