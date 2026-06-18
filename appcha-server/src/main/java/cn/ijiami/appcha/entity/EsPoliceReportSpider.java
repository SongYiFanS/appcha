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
@ApiModel(value = "EsPoliceReportSpider", description = "es中公众号警情采集实体类")
@Document(indexName = "zy_masp_police_report_spider")
@Data
public class EsPoliceReportSpider extends EsBusinessObject {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("页面发布文本信息")
    @JsonProperty("content")
    @Field("content")
    private String content;
    
    @ApiModelProperty("详情页url")
    @JsonProperty("detail_url")
    @Field("detail_url")
    private String detailUrl;
    
    @ApiModelProperty("发布时间")
    @JsonProperty("publish_time")
    @Field("publish_time")
    private String publishTime;
    
    @ApiModelProperty("采集时间")
    @JsonProperty("spider_time")
    @Field("spider_time")
    private String spiderTime;
    
    @ApiModelProperty("标题")
    @JsonProperty("title")
    @Field("title")
    private String title;
    
    @ApiModelProperty("关联线索")
	@JsonProperty("relation_clue")
	@Field("relation_clue")
	private String relationClue;
    
    @ApiModelProperty("数据来源")
	@JsonProperty("data_source")
	@Field("data_source")
	private String dataSource;
    
    @ApiModelProperty("所属地区")
	@JsonProperty("belong_area")
	@Field("belong_area")
	private String belongArea;
    
    @ApiModelProperty("关联app")
    @JsonProperty("relation_app")
    @Field("relation_app")
    private List<EsRelationApp> relationApp;
}
