package cn.ijiami.appcha.entity.armp;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.sql.Timestamp;


/**
 * 实体类 BulletinApp
 * @author ZH
 * @version 1.0
 */
@ApiModel(value = "BulletinApp", description = "通报应用信息实体类")
@Data
@TableName(value = "zy_masp_bulletin_app")
public class BulletinApp implements Serializable{

	private static final long serialVersionUID = 1L;

	@TableId(value = "id",type = IdType.AUTO)
	private Long id;
	
	@ApiModelProperty(value = "通报信息采集id")
	private Long bulletinSpiderId;
	
	@ApiModelProperty(value = "匹配平台资产id")
	private String armpAppId;
	
	@ApiModelProperty(value = "包名")
	private String packageName;
	
	@ApiModelProperty(value = "签名MD5")
	private String signMd5;
	
	@ApiModelProperty(value = "匹配平台资产方式")
	private Integer matchType;

	@ApiModelProperty(value = "最近一次匹配时间")
	private Timestamp matchTime;
	
	@ApiModelProperty(value = "应用类型(1-Android 2- iOS 3-公众号 4-小程序)")
	private String appType;
	
	@ApiModelProperty(value = "应用包文件MD5")
	private String packageMd5;
	
	@ApiModelProperty(value = "应用名称")
	private String name;
	
	@ApiModelProperty(value = "应用版本")
	private String appVersion;
	
	@ApiModelProperty(value = "运营主体id")
	private String bussinessSubjectId;
	
	@ApiModelProperty(value = "运营主体名称")
	private String bussinessSubjectName;
	
	@ApiModelProperty(value = "渠道id")
	private String channelId;
	
	@ApiModelProperty(value = "应用来源渠道名称")
	private String channelName;
	
	@ApiModelProperty(value = "所涉问题")
	private String problem;
	
	@ApiModelProperty(value = "通报主管部门")
	private String bulletinOrgan;
	
	@ApiModelProperty(value = "通报批次")
	private String bulletinBatchNumber;
	
	@ApiModelProperty(value = "通报链接")
	private String bulletinPageUrl;

	@ApiModelProperty("通报下架")
	private String bulletinOffShelf;
	
	@ApiModelProperty(value = "下载地址（外部）")
	private String outDownUrl;
	
	@ApiModelProperty(value = "通报时间")
	private Timestamp bulletinTime;

	/**
	 * 对象创建时间，一般指存储入库的时间
	 */
	private Timestamp createTime;

	/**
	 * 对象创建用户ID
	 */
	private String createUserId;

	/**
	 * 创建人登录帐号名称
	 */
	private String createUserLoginname;

}
