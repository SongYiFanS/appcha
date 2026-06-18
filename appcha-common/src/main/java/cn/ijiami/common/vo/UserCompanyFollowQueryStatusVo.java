package cn.ijiami.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserCompanyFollowQueryStatusVo {

    /**
     * 是否关注
     */
    private boolean isFocus;

    /**
     * 关注时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime focusTime;

    /**
     * 异动次数
     */
    private Integer changeNumber;

    /**
     * 未读异动记录
     */
    private Integer unreadChangeNumber;
}
