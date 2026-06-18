package cn.ijiami.common.response;

import lombok.Data;

@Data
public class SaTokenInfoResponse {
    public String tokenName;
    public String tokenValue;
    public Boolean isLogin;
    public Object loginId;
    public String loginType;
    public long tokenTimeout;
    public long sessionTimeout;
    public long tokenSessionTimeout;
    public long tokenActivityTimeout;
    public String loginDevice;
    public String tag;
}