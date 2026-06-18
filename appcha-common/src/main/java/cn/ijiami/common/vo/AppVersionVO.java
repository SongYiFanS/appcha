package cn.ijiami.common.vo;

import lombok.Data;

/**
 * @author dzy
 * 应用版本返回
 */
@Data
public class AppVersionVO {

    private Long id;

    /**
     * 应用类型
     */
    private String appType;

    /**
     * 应用版本
     */
    private String appVersion;

    /**
     * 更新内容
     */
    private String updateContent;

    /**
     * 下载url
     */
    private String downloadUrl;

    /**
     * 用于比较大小
     */
    private Long buildCode;

    /**
     * 用于强制更新
     */
    private Integer forceUpdate;

    /**
     * 用于判断是否审批中，审批中禁止强制
     */
    private Integer isApproving;

}
