package cn.ijiami.job.entity.es;


import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "EsDomain", description = "es中域名实体类")
public class EsDomain {

	@ApiModelProperty("域名")
	@JsonProperty("domain")
	private String domain;

	@ApiModelProperty("静态")
	@JsonProperty("flag_static")
	@Field("flag_static")
	private Integer flagStatic;

	@ApiModelProperty("动态")
	@JsonProperty("flag_dynamic")
	@Field("flag_dynamic")
	private Integer flagDynamic;



	public String getDomain() {
		return domain;
	}

	public void setDomain(String domain) {
		this.domain = domain;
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

	public EsDomain(String domain, Integer flagStatic, Integer flagDynamic) {
		super();
		this.domain = domain;
		this.flagStatic = flagStatic;
		this.flagDynamic = flagDynamic;
	}

	public EsDomain() {
		super();
	}

}
