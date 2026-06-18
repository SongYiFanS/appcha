package cn.ijiami.common.dto;

import cn.ijiami.common.enums.PushTypeEnum;
import cn.ijiami.common.enums.StatusPushTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
/**
 * 状态发送给stomp的 DTO
 */
public class StatusPushStompDTO {
    /**
     * 调用方需要提供推送的 id列表
     */
    @ApiModelProperty("调用方需要提供推送的id列表")
    private List<String> idList;

    /**
     * 拓展参数 可不传
     */
    @ApiModelProperty("拓展参数")
    private String extParam;


    /**
     * 调用方需要提供推送的 id列表对应状态
     */
    @ApiModelProperty("状态")
    private Integer status;

    /**
     * 用户id 引用发需要提供
     */
    private Long userId;

    /**
     * 用户名 引用发需要提供
     */
    private String username;

    /**
     * 状态推送类型
     */
    private StatusPushTypeEnum statusPushType;

    /**
     * 推送方式
     */
    private PushTypeEnum pushTypeEnum;


    private String title;

    /**
     * 提醒文案  #分割   标题#内容
     */
    private String content;
}
