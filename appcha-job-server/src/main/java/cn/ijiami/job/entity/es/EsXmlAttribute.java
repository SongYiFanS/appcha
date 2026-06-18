package cn.ijiami.job.entity.es;


import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "EsXmlAttribute", description = "es中解析应用包xml文件属性实体类")
public class EsXmlAttribute {

	@ApiModelProperty("xml属性名称")
	@JsonProperty("attribute_name")
	@Field("attribute_name")
	private String attributeName;
	
	@ApiModelProperty("xml属性值")
	@JsonProperty("attribute_value")
	@Field("attribute_value")
	private String attributeValue;

	public String getAttributeName() {
		return attributeName;
	}

	public void setAttributeName(String attributeName) {
		this.attributeName = attributeName;
	}

	public String getAttributeValue() {
		return attributeValue;
	}

	public void setAttributeValue(String attributeValue) {
		this.attributeValue = attributeValue;
	}
	
	
}
