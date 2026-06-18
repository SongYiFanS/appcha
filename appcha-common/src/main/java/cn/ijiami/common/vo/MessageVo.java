package cn.ijiami.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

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
public class MessageVo implements Serializable {

	private static final long serialVersionUID = 1L;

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
	private Long sender;

	/**
	 * 接收人
	 */
	@ApiModelProperty(value = "接收人")
	private Long receiver;

	/**
	 * 发送时间
	 */
	@ApiModelProperty(value = "发送时间")
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime sendTime;

	/**
	 * 消息状态（1=已读；2=未读；3=发送失败）
	 */
	@ApiModelProperty(value = "消息状态（1=已读；2=未读；3=发送失败；4=已删除）")
	private Integer status;

	/**
	 * 是否重发(1=否；2=是)
	 */
	@ApiModelProperty(value = "是否重发(1=否；2=是)")
	private String isRepeatSend;

	/**
	 * 消息通知类型（1：短信；2：邮件）
	 */
	@ApiModelProperty(value = "消息通知类型（1：短信；2：邮件）")
	private String notificationType;

	/**
	 * 创建人
	 */
	@ApiModelProperty(value = "创建人")
	private Long createdBy;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createdTime;

}