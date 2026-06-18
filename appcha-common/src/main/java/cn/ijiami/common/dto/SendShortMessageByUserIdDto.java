package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName sendShortMessageByUserIdDto
 * @Description TODO
 * @Author dds
 * @Date 2025/9/12 15:06
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "sendShortMessageByUserIdDto", description = "基于用户id发送短信")
public class SendShortMessageByUserIdDto {
    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("消息内容")
    private String msg;

    @ApiModelProperty("模板id")
    private Integer templateId;
}
