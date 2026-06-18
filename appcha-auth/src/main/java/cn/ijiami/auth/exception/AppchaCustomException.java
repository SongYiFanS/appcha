package cn.ijiami.auth.exception;

import cn.ijiami.framework.common.enums.HttpStatusEnum;

public class AppchaCustomException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private Integer status;
    private Object data;

    public AppchaCustomException(String message) {
        super(message);
        this.status = HttpStatusEnum.FAIL.getValue();
    }

    public AppchaCustomException(String message,Integer status){
        super(message);
        this.status = status;
    }

    public Integer getStatus() {
        return this.status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Object getData() {
        return this.data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
