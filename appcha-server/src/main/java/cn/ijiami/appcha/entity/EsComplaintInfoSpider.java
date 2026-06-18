package cn.ijiami.appcha.entity;

import cn.zyn.framework.es.domain.EsBusinessObject;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;

import java.util.List;

/**
 * @Author zhangheng
 */
@ApiModel(value = "EsComplaintInfoSpider", description = "es中投诉信息采集实体类")
@Document(indexName = "zy_masp_complaint_info_spider")
@Data
public class EsComplaintInfoSpider extends EsBusinessObject {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("投诉内容")
    @JsonProperty("complaint_content")
    @Field("complaint_content")
    private String complaintContent;
    
    @ApiModelProperty("投诉对象")
    @JsonProperty("complaint_obj")
    @Field("complaint_obj")
    private String complaintObj;
    
    @ApiModelProperty("投诉发布时间")
    @JsonProperty("complaint_time")
    @Field("complaint_time")
    private String complaintTime;
    
    @ApiModelProperty("投诉标题")
    @JsonProperty("complaint_title")
    @Field("complaint_title")
    private String complaintTitle;
    
    @ApiModelProperty("采集时间")
    @JsonProperty("spider_time")
    @Field("spider_time")
    private String spiderTime;
    
    @ApiModelProperty("原文url")
    @JsonProperty("web_url")
    @Field("web_url")
    private String webUrl;
    
    @ApiModelProperty("投诉商家名称")
    @JsonProperty("merchant_name")
    @Field("merchant_name")
    private String merchantName;
    
    @ApiModelProperty("关联线索")
	@JsonProperty("relation_clue")
	@Field("relation_clue")
	private String relationClue;
    
    @ApiModelProperty("数据来源")
	@JsonProperty("data_source")
	@Field("data_source")
	private String dataSource;
    
    @ApiModelProperty("关联app")
    @JsonProperty("relation_app")
    @Field("relation_app")
    private List<EsRelationApp> relationApp;

}
