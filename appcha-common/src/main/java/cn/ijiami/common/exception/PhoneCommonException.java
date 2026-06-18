package cn.ijiami.common.exception;

import cn.ijiami.framework.common.enums.HttpStatusEnum;

public class PhoneCommonException extends RuntimeException{
    private static final long serialVersionUID = 1L;
    private Integer status;
    private Object data;

    public PhoneCommonException(String message) {
        super(message);
        this.status = HttpStatusEnum.FAIL.getValue();
    }

}
