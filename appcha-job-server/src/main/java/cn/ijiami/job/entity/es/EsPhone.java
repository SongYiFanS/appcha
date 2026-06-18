package cn.ijiami.job.entity.es;


import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "EsPhone", description = "es提取应用包电话号实体类")
public class EsPhone {
	
	@ApiModelProperty("联系电话")
	@JsonProperty("phone")
	private String phone;

	@ApiModelProperty("是否为静态提取 1:是")
	@JsonProperty("flag_static")
	@Field("flag_static")
	private Integer flagStatic;

	@ApiModelProperty("是否为动态提取 1:是")
	@JsonProperty("flag_dynamic")
	@Field("flag_dynamic")
	private Integer flagDynamic;


	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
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
