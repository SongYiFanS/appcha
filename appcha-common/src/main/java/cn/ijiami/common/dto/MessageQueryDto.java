package cn.ijiami.common.dto;

import cn.ijiami.framework.common.pager.Pager;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 消息查询Dto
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
public class MessageQueryDto extends Pager {

	/**
	 * 消息id
	 */
	@ApiModelProperty(value = "消息id")
	private Long id;

	/**
	 * 消息类型（1：系统消息；2：费用提醒）
	 */
	@ApiModelProperty(value = "消息类型（1：系统消息；2：费用提醒）")
	private int type;

	/**
	 * 微信
	 */
	@ApiModelProperty(value = "消息标题")
	private String title;

	/**
	 * 消息体
	 */
	@ApiModelProperty(value = "消息体")
	private String content;

	/**
	 * 发送人
	 */
	@ApiModelProperty(value = "发送人")
	private String sender;

	/**
	 * 接收人
	 */
	@ApiModelProperty(value = "接收人")
	private String receiver;

	/**
	 * 发送时间
	 */
	@ApiModelProperty(value = "发送时间")
	private LocalDateTime sendTime;

	/**
	 * 消息状态（1=已读；2=未读；3=发送失败; 4=已删除）
	 */
	@ApiModelProperty(value = "消息状态（1=已读；2=未读；3=发送失败; 4=已删除）")
	private Integer status;

	/**
	 * 消息通知类型（1：短信；2：邮件）
	 */
	@ApiModelProperty(value = "消息通知类型（1：短信；2：邮件）")
	private Integer notificationType;

}