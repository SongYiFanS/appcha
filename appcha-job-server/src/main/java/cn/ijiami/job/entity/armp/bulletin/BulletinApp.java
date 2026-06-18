package cn.ijiami.job.entity.armp.bulletin;

import java.io.Serializable;
import java.sql.Timestamp;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 实体类 BulletinApp
 * @author ZH
 * @version 1.0
 */
@ApiModel(value = "BulletinApp", description = "通报应用信息实体类")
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
	
	@ApiModelProperty(value = "最近匹配平台资产时间")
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

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getAppType() {
		return appType;
	}

	public void setAppType(String appType) {
		this.appType = appType;
	}


	public Long getBulletinSpiderId() {
		return bulletinSpiderId;
	}

	public void setBulletinSpiderId(Long bulletinSpiderId) {
		this.bulletinSpiderId = bulletinSpiderId;
	}

	public Integer getMatchType() {
		return matchType;
	}

	public void setMatchType(Integer matchType) {
		this.matchType = matchType;
	}

	public Timestamp getMatchTime() {
		return matchTime;
	}

	public void setMatchTime(Timestamp matchTime) {
		this.matchTime = matchTime;
	}

	public String getPackageName() {
		return packageName;
	}

	public void setPackageName(String packageName) {
		this.packageName = packageName;
	}

	public String getSignMd5() {
		return signMd5;
	}

	public void setSignMd5(String signMd5) {
		this.signMd5 = signMd5;
	}

	public String getPackageMd5() {
		return packageMd5;
	}

	public void setPackageMd5(String packageMd5) {
		this.packageMd5 = packageMd5;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getAppVersion() {
		return appVersion;
	}

	public void setAppVersion(String appVersion) {
		this.appVersion = appVersion;
	}

	public String getBussinessSubjectId() {
		return bussinessSubjectId;
	}

	public void setBussinessSubjectId(String bussinessSubjectId) {
		this.bussinessSubjectId = bussinessSubjectId;
	}

	public String getBussinessSubjectName() {
		return bussinessSubjectName;
	}

	public void setBussinessSubjectName(String bussinessSubjectName) {
		this.bussinessSubjectName = bussinessSubjectName;
	}

	public String getChannelId() {
		return channelId;
	}

	public void setChannelId(String channelId) {
		this.channelId = channelId;
	}

	public String getChannelName() {
		return channelName;
	}

	public void setChannelName(String channelName) {
		this.channelName = channelName;
	}

	public String getProblem() {
		return problem;
	}

	public void setProblem(String problem) {
		this.problem = problem;
	}

	public String getBulletinOrgan() {
		return bulletinOrgan;
	}

	public void setBulletinOrgan(String bulletinOrgan) {
		this.bulletinOrgan = bulletinOrgan;
	}

	public String getBulletinBatchNumber() {
		return bulletinBatchNumber;
	}

	public void setBulletinBatchNumber(String bulletinBatchNumber) {
		this.bulletinBatchNumber = bulletinBatchNumber;
	}

	public String getBulletinPageUrl() {
		return bulletinPageUrl;
	}

	public void setBulletinPageUrl(String bulletinPageUrl) {
		this.bulletinPageUrl = bulletinPageUrl;
	}

	public String getOutDownUrl() {
		return outDownUrl;
	}

	public void setOutDownUrl(String outDownUrl) {
		this.outDownUrl = outDownUrl;
	}

	public Timestamp getBulletinTime() {
		return bulletinTime;
	}

	public void setBulletinTime(Timestamp bulletinTime) {
		this.bulletinTime = bulletinTime;
	}

	public String getArmpAppId() {
		return armpAppId;
	}

	public void setArmpAppId(String armpAppId) {
		this.armpAppId = armpAppId;
	}

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public String getCreateUserId() {
		return createUserId;
	}

	public void setCreateUserId(String createUserId) {
		this.createUserId = createUserId;
	}

	public String getCreateUserLoginname() {
		return createUserLoginname;
	}

	public void setCreateUserLoginname(String createUserLoginname) {
		this.createUserLoginname = createUserLoginname;
	}

	@Override
	public String toString() {
		return "BulletinApp [id=" + id + ", bulletinSpiderId=" + bulletinSpiderId + ", armpAppId=" + armpAppId
				+ ", packageName=" + packageName + ", signMd5=" + signMd5 + ", matchType=" + matchType + ", appType="
				+ appType + ", packageMd5=" + packageMd5 + ", name=" + name + ", appVersion=" + appVersion
				+ ", bussinessSubjectId=" + bussinessSubjectId + ", bussinessSubjectName=" + bussinessSubjectName
				+ ", channelId=" + channelId + ", channelName=" + channelName + ", problem=" + problem
				+ ", bulletinOrgan=" + bulletinOrgan + ", bulletinBatchNumber=" + bulletinBatchNumber
				+ ", bulletinPageUrl=" + bulletinPageUrl + ", outDownUrl=" + outDownUrl + ", bulletinTime="
				+ bulletinTime + ", createTime=" + createTime + ", createUserId=" + createUserId
				+ ", createUserLoginname=" + createUserLoginname + "]";
	}

}
