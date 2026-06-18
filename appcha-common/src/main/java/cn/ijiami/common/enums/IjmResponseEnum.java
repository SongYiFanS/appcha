package cn.ijiami.common.enums;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

/**
 * @author ljs
 * @date 2019/2/15
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum IjmResponseEnum {
    /**
     * 没有原包解压码
     */
    NO_SOURCE_ZIP_CODE(101, "系统当前没有原包解压码，请设置原包解压码后方可下载原包\n步骤：系统管理-设置原包解压码"),
    CHANNEL_PACKAGE_DEL(201,"部分渠道包已被删除或不存在");
    @Getter
    @Setter
    private int status;
    @Getter
    @Setter
    private String message;

    IjmResponseEnum(int status, String message) {
        this.status = status;
        this.message = message;
    }
}
