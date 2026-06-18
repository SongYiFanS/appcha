package cn.ijiami.auth.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.hutool.core.collection.CollUtil;
import cn.ijiami.framework.common.enums.HttpStatusEnum;
import cn.ijiami.framework.common.exception.IjiamiApplicationException;
import cn.ijiami.framework.common.response.BaseResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class AppchaExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(AppchaExceptionHandler.class);

    public AppchaExceptionHandler() {
    }

    @ExceptionHandler({Exception.class})
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public BaseResponse<?> handleException(Exception e) {
        log.error(e.getMessage(), e);
        BaseResponse<String> response = new BaseResponse();
        response.setMessage("服务器异常");
        response.setStatus(HttpStatusEnum.FAIL.getValue());
        return response;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class})
    @ResponseStatus(HttpStatus.OK)
    public BaseResponse<?> handleException(HttpMessageNotReadableException e) {
        log.error(e.getMessage(), e);
        BaseResponse<String> response = new BaseResponse();
        response.setMessage("参数格式有误");
        response.setStatus(HttpStatusEnum.FAIL.getValue());
        return response;
    }

    @ExceptionHandler({AppchaCustomException.class})
    @ResponseStatus(HttpStatus.OK)
    public BaseResponse<?> handleEncCustomException(AppchaCustomException e) {
        log.error(e.getMessage(), e);
        BaseResponse<Object> response = new BaseResponse();
        response.setMessage(e.getMessage());
        if (e.getStatus() != null) {
            response.setStatus(e.getStatus());
        } else {
            response.setStatus(HttpStatusEnum.FAIL.getValue());
        }

        response.setData(e.getData());
        return response;
    }

    @ExceptionHandler({MethodArgumentNotValidException.class})
    @ResponseStatus(HttpStatus.OK)
    public BaseResponse<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.error(e.getMessage(), e);
        BaseResponse<String> response = new BaseResponse();
        List<ObjectError> errors = e.getBindingResult().getAllErrors();
        if (CollUtil.isNotEmpty(errors)) {
            response.setMessage(((ObjectError)errors.get(0)).getDefaultMessage());
        }

        response.setStatus(HttpStatusEnum.FAIL.getValue());
        return response;
    }

    @ExceptionHandler({IllegalArgumentException.class, IjiamiApplicationException.class})
    @ResponseStatus(HttpStatus.OK)
    public BaseResponse<?> handleEncCustomException(Exception e) {
        log.error(e.getMessage(), e);
        BaseResponse<String> response = new BaseResponse<>();
        response.setMessage(e.getMessage());
        response.setStatus(HttpStatusEnum.FAIL.getValue());
        return response;
    }

    @ExceptionHandler(NotLoginException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public BaseResponse<?> notLoginException(NotLoginException e) {
        BaseResponse<String> response = new BaseResponse<>();
        int code = e.getCode();
        //根据code值，创建response对象返回
        if(code == 11014){
            response.setMessage("您已被迫下线，请重新登录");
        } else if (code == 11013){
            response.setMessage("登录已超时，请重新登录");
        } else if (code == 11012){
            response.setMessage("Token无效，请重新登录");
        } else if (code == 11015){
            response.setMessage("Token已被踢下线，请重新登录");
        } else if (code == 11011){
            response.setMessage("未能读取到有效Token");
        } else {
            response.setMessage("请重新登录");
        }
        response.setStatus(code);
        return response;
    }
}
