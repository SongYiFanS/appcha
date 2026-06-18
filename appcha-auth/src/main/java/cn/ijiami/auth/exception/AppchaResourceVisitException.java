package cn.ijiami.auth.exception;

import cn.ijiami.framework.common.enums.HttpStatusEnum;

/*** @ClassName AppchaResourceVisitException
 * @Description 资源访问异常
 * @Author dds
 * @Date 2025/10/16 16:13
 */
public class AppchaResourceVisitException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private Integer status;
    private Object data;

    public AppchaResourceVisitException(String message) {
        super(message);
        this.status = HttpStatusEnum.FAIL.getValue();
    }

    public AppchaResourceVisitException(String message,Integer status){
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
