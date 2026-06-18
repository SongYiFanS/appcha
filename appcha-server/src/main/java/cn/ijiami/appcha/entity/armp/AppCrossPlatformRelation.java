package cn.ijiami.appcha.entity.armp;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * Android 与 iOS 应用跨平台关联关系表实体
 * @author assistant
 */
@ApiModel(value = "AppCrossPlatformRelation", description = "Android 与 iOS 应用跨平台关联关系表实体")
@Data
@TableName("zy_masp_app_cross_platform_relation")
public class AppCrossPlatformRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联的 Android 应用 ID (指向 app_market_info.id)
     */
    @TableField("android_app_id")
    private String androidAppId;

    /**
     * 关联的 iOS 应用 ID (指向 app_market_info.id)
     */
    @TableField("ios_app_id")
    private String iosAppId;

    /**
     * 匹配类型: 1(七麦关系), 2(同名关系)
     */
    @TableField("match_type")
    private Integer matchType;

    /**
     * 建立关系时间
     */
    @TableField("create_time")
    private Date createTime;

}