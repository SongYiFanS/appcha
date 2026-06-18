package cn.ijiami.pay.entity;

import cn.ijiami.auth.entity.DbEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author cyl
 * @since 2023-03-27
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("pay_fapiao_company")
@ApiModel(value="PayFapiaoCompany对象", description="")
public class PayFapiaoCompany extends DbEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "发票公司名称")
    @TableField("company_name")
    private String companyName;

    @ApiModelProperty(value = "纳税人识别号")
    @TableField("taxpay_no")
    private String taxpayNo;

    @ApiModelProperty(value = "公司地址")
    @TableField("company_address")
    private String companyAddress;

    @ApiModelProperty(value = "公司电话")
    @TableField("company_tel")
    private String companyTel;

    @ApiModelProperty(value = "开户行")
    @TableField("open_bank")
    private String openBank;

    @ApiModelProperty(value = "银行账户")
    @TableField("bank_account")
    private String bankAccount;

    @ApiModelProperty(value = "显示状态 2-不显示、1-显示")
    @TableField("is_show")
    private Integer isShow;

}
