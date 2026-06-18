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
 * @date 2026-3-13 15:17
 */

@Data
@TableName(value = "zy_masp_algorithm")
@ApiModel(value = "AlgorithmInfo", description = "深度合成算法实体")
public class AlgorithmInfo {

    @TableId(value = "id")
    @ApiModelProperty(value = "主键ID", example = "1")
    private String id;

    @TableField(value = "algorithm_name")
    @ApiModelProperty(value = "算法名称", example = "推荐算法")
    private String algorithmName;

    @TableField(value = "algorithm_record_number")
    @ApiModelProperty(value = "算法备案号", example = "BJ-2024-0001")
    private String algorithmRecordNumber;

    @TableField(value = "algorithm_company")
    @ApiModelProperty(value = "算法主体公司", example = "某某科技有限公司")
    private String algorithmCompany;

    @TableField(value = "algorithm_description")
    @ApiModelProperty(value = "算法描述", example = "用于内容推荐")
    private String algorithmDescription;

    @TableField(value = "algorithm_category")
    @ApiModelProperty(value = "算法分类", example = "推荐类")
    private String algorithmCategory;

    @TableField(value = "application_products")
    @ApiModelProperty(value = "应用产品", example = "APP、小程序")
    private String applicationProducts;

    @TableField(value = "type")
    @ApiModelProperty(value = "类型", example = "新增")
    private String type;

    @TableField(value = "algorithm_logout_time")
    @ApiModelProperty(value = "注销时间", example = "2025-01-01")
    private String algorithmLogoutTime;

    @TableField(value = "company_role")
    @ApiModelProperty(value = "公司角色", example = "主体")
    private String companyRole;

    @TableField(value = "remark")
    @ApiModelProperty(value = "备注", example = "无")
    private String remark;

    @TableField(value = "algorithm_publish_date")
    @ApiModelProperty(value = "算法发布时间", example = "2025-03-13 10:00:00")
    private Date algorithmPublishDate;

    @TableField(value = "url")
    @ApiModelProperty(value = "链接地址", example = "https://example.com")
    private String url;

}
