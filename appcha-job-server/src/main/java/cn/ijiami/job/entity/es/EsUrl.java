package cn.ijiami.job.entity.es;


import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "EsUrl", description = "es提取应用包Url地址实体类")
@Data
public class EsUrl {
	
	@ApiModelProperty("url")
	@JsonProperty("url")
	private String url;

	@ApiModelProperty("是否为静态提取 1:是")
	@JsonProperty("flag_static")
	@Field("flag_static")
	private Integer flagStatic;

	@ApiModelProperty("是否为动态提取 1:是")
	@JsonProperty("flag_dynamic")
	@Field("flag_dynamic")
	private Integer flagDynamic;
	
	@ApiModelProperty("域名")
	@JsonProperty("domain")
	@Field("domain")
	private String domain;
	
	@ApiModelProperty("ip")
	@JsonProperty("ip")
	@Field("ip")
	private String ip;
	
	@ApiModelProperty("ip归属地")
	@JsonProperty("ip_location")
	@Field("ip_location")
	private String ipLocation;
	
	@ApiModelProperty("ip境内外 1:境外0:境内")
	@JsonProperty("flag_outside")
	@Field("flag_outside")
	private Integer flagOutside;
	
	@ApiModelProperty("文件位置")
	@JsonProperty("location_file")
	@Field("location_file")
	private String locationFile;
	

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public Integer getFlagStatic() {
		return flagStatic;
	}

	public void setFlagStatic(Integer flagStatic) {
		this.flagStatic = flagStatic;
	}

	public Integer getFlagDynamic() {
		return flagDynamic;
	}

	public void setFlagDynamic(Integer flagDynamic) {
		this.flagDynamic = flagDynamic;
	}

	public String getDomain() {
		return domain;
	}

	public void setDomain(String domain) {
		this.domain = domain;
	}

	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	public String getIpLocation() {
		return ipLocation;
	}

	public void setIpLocation(String ipLocation) {
		this.ipLocation = ipLocation;
	}

	public Integer getFlagOutside() {
		return flagOutside;
	}

	public void setFlagOutside(Integer flagOutside) {
		this.flagOutside = flagOutside;
	}

	public String getLocationFile() {
		return locationFile;
	}

	public void setLocationFile(String locationFile) {
		this.locationFile = locationFile;
	}

}
