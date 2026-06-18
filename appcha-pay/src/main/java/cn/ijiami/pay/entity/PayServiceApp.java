package cn.ijiami.pay.entity;

import cn.ijiami.auth.entity.DbEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author cyl
 * @since 2023-04-07
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("pay_service_app")
@ApiModel(value="PayServiceApp对象", description="PayServiceApp对象")
public class PayServiceApp extends DbEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "服务client_id")
    @TableField("client_id")
    private String clientId;

    @ApiModelProperty(value = "服务名称")
    @TableField("app_name")
    private String appName;

    @ApiModelProperty(value = "支付公钥")
    @TableField("public_key")
    private String publicKey;

    @ApiModelProperty(value = "通知URL")
    @TableField("notice_url")
    private String noticeUrl;

    @ApiModelProperty(value = "用户显示状态 2-不显示、1-显示")
    @TableField("is_show")
    private Integer isShow;

}
