package cn.ijiami.appcha.entity.armp;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author syf
 * @date 2026-3-13 15:23
 */

@Data
@TableName(value = "zy_masp_ai_server_register")
@ApiModel(value = "AiServerRegister", description = "生成式人工智能服务登记实体")
public class AiServerRegister {

    @TableId(value = "id")
    @ApiModelProperty(value = "主键ID", example = "1")
    private String id;

    @TableField(value = "application_function_name")
    @ApiModelProperty(value = "应用功能名称", example = "在线支付")
    private String applicationFunctionName;

    @TableField(value = "register_company")
    @ApiModelProperty(value = "备案公司", example = "某某科技有限公司")
    private String registerCompany;

    @TableField(value = "register_number")
    @ApiModelProperty(value = "备案编号", example = "ICP备123456号")
    private String registerNumber;

    @TableField(value = "register_time")
    @ApiModelProperty(value = "备案时间", example = "2025-03-13 10:00:00")
    private Date registerTime;

    @TableField(value = "dependency")
    @ApiModelProperty(value = "属地", example = "属地")
    private String dependency;

    @TableField(value = "pdf_url")
    @ApiModelProperty(value = "PDF地址", example = "https://example.com/file.pdf")
    private String pdfUrl;

    @TableField(value = "from_url")
    @ApiModelProperty(value = "来源地址", example = "https://example.com")
    private String fromUrl;

}
