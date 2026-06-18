package cn.ijiami.common.dto;

import cn.ijiami.common.enums.StatusPushTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StatusPushDTO {

    /**
     * 调用方需要提供推送的 id列表
     */
    @ApiModelProperty("调用方需要提供推送的id列表")
    @NotNull(message = "idList不能为空")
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
    @NotNull(message = "status 不能为空")
    private Integer status;

    /**
     * 用户id 引用发需要提供
     */
    @NotNull(message = "userId不能为空")
    private Long userId;

    /**
     * 用户名 引用发需要提供
     */
    @NotNull(message = "username不能为空")
    private String username;

    /**
     * 状态推送类型
     */
    @NotNull(message = "statusPushType 不能为null")
    private StatusPushTypeEnum statusPushType;

}
