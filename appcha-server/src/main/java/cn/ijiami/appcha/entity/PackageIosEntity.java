package cn.ijiami.appcha.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@TableName("zy_masp_package_ios_company")
@ApiModel(value="package_ios表", description="package_ios表")
public class PackageIosEntity {

    @ApiModelProperty(value = "ID")
    @TableId(value = "id")
    private String id;

    @ApiModelProperty(value = "应用包id")
    @TableField(value = "package_id")
    private String packageId;

    @ApiModelProperty(value = "企业id")
    @TableField(value = "company_id")
    private String companyId;

    @ApiModelProperty(value = "ios id")
    @TableField(value = "ios_app_id")
    private String iosAppId;

    @ApiModelProperty(value = "createTime")
    @TableField(value = "create_time")
    private Date createTime;
}
