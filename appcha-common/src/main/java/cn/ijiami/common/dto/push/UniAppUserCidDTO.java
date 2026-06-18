package cn.ijiami.common.dto.push;

import lombok.Data;

@Data
public class UniAppUserCidDTO {
    private String cid;
    private Long userId;
    /**
     * 手机品牌
     */
    private String phoneBrand;
    /**
     * 手机型号
     */
    private String phoneModel;
    /**
     *设备ID
     */
    private String deviceId;
}
