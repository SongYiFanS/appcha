package cn.ijiami.job.entity.es;


import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "EsIp", description = "es提取应用包IP地址实体类")
public class EsIp {
	
	@ApiModelProperty("ip地址")
	@JsonProperty("ip")
	private String ip;

	@ApiModelProperty("是否为静态提取 1:是")
	@JsonProperty("flag_static")
	@Field("flag_static")
	private Integer flagStatic;

	@ApiModelProperty("是否为动态提取 1:是")
	@JsonProperty("flag_dynamic")
	@Field("flag_dynamic")
	private Integer flagDynamic;



	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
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

	public EsIp(String ip, Integer flagStatic, Integer flagDynamic) {
		super();
		this.ip = ip;
		this.flagStatic = flagStatic;
		this.flagDynamic = flagDynamic;
	}

	public EsIp() {
		super();
	}

}
