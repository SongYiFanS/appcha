package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 消息Dto
 *
 * @author penghairong
 * @data 2023-03-23
 *
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageUpdateStatusDto {

	/**
	 * 消息id
	 */
	@ApiModelProperty(value = "消息id")
	private Long id;

	/**
	 * 消息状态（1=已读；2=未读；3=发送失败; 4=已删除）
	 */
	@ApiModelProperty(value = "消息状态（1=已读；2=未读；3=发送失败; 4=已删除）")
	private Integer status;

}