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
 * @date 2026-3-13 15:22
 */

@Data
@TableName(value = "zy_masp_ai_server_record")
@ApiModel(value = "AiServerRecord", description = "生成式人工智能服务备案实体")
public class AiServerRecord {

    @TableId(value = "id")
    @ApiModelProperty(value = "主键ID", example = "1")
    private String id;

    @TableField(value = "model_name")
    @ApiModelProperty(value = "模型名称", example = "智能推荐模型")
    private String modelName;

    @TableField(value = "record_company")
    @ApiModelProperty(value = "备案公司", example = "某某科技有限公司")
    private String recordCompany;

    @TableField(value = "record_number")
    @ApiModelProperty(value = "备案编号", example = "MODEL2025001")
    private String recordNumber;

    @TableField(value = "record_time")
    @ApiModelProperty(value = "备案时间", example = "2025-03-13 10:00:00")
    private Date recordTime;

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
