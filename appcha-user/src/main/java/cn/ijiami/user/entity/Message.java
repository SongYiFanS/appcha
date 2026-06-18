package cn.ijiami.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 消息实体类
 *
 * @author penghairong
 * @data 2023-03-23
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName(value = "message")
@ApiModel(value = "Message", description = "消息实体类")
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class Message {

	private static final long serialVersionUID = 1L;

	/**
	 * 消息id
	 */
	@TableId(value = "id", type = IdType.AUTO)
	@ApiModelProperty(value = "消息id", example = "1")
	private Long id;

	/**
	 * 消息类型（1：系统消息；2：费用提醒）
	 */
	@TableField(value = "type")
    @ApiModelProperty(value = "消息类型（1：系统消息；2：费用提醒）")
	private Integer type;

	/**
	 * 微信
	 */
	@TableField(value = "title")
    @ApiModelProperty(value = "消息标题")
	private String title;

	/**
	 * 消息体
	 */
	@TableField(value = "content")
    @ApiModelProperty(value = "消息体")
	private String content;

	/**
	 * 发送人
	 */
	@TableField(value = "sender")
    @ApiModelProperty(value = "发送人")
	private Long sender;

	/**
	 * 接收人
	 */
	@TableField(value = "receiver")
    @ApiModelProperty(value = "接收人")
	private Long receiver;

	/**
	 * 发送时间
	 */
	@TableField(value = "send_time")
    @ApiModelProperty(value = "发送时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime sendTime;

	/**
	 * 消息状态（1=已读；2=未读；3=发送失败；4=已删除）
     * 默认为未读
	 */
	@TableField(value = "status")
    @ApiModelProperty(value = "消息状态（1=已读；2=未读；3=发送失败；4=已删除）")
	private Integer status = 2;

	/**
	 * 是否重发(1=否；2=是)
	 */
	@TableField(value = "is_repeat_send")
    @ApiModelProperty(value = "是否重发(1=否；2=是)")
	private Integer isRepeatSend = 1;

	/**
	 * 消息通知类型（1：短信；2：邮件）
	 */
	@TableField(value = "notification_type")
    @ApiModelProperty(value = "消息通知类型（1：短信；2：邮件）")
	private Integer notificationType;

	/**
	 * 创建人
	 */
	@TableField(value = "created_by")
    @ApiModelProperty(value = "创建人")
	private Long createdBy;

	/**
	 * 创建时间
	 */
	@TableField(value = "created_time")
    @ApiModelProperty(value = "创建时间")
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createdTime;

	/**
	 * 租户ID
	 */
	@TableField(value = "tenant_id")
    @ApiModelProperty(value = "租户ID")
	private Long tenantId;

}