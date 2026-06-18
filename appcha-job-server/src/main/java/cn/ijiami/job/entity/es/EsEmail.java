package cn.ijiami.job.entity.es;


import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "EsEmail", description = "es中邮件实体类")
public class EsEmail {

	@ApiModelProperty("邮件")
	@JsonProperty("email")
	private String email;

	@ApiModelProperty("静态")
	@JsonProperty("flag_static")
	@Field("flag_static")
	private Integer flagStatic;

	@ApiModelProperty("动态")
	@JsonProperty("flag_dynamic")
	@Field("flag_dynamic")
	private Integer flagDynamic;


	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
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


}
