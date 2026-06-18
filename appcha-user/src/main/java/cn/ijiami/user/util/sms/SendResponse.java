package cn.ijiami.user.util.sms;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SendResponse {
    private int code = -1;
    private String msg;
}