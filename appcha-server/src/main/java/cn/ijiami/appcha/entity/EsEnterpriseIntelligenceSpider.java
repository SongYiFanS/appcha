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
 * @author SongYiFan
 * @create 2024-8-29
 */
@ApiModel(value = "EsEnterpriseIntelligenceSpider", description = "es中企业情报采集实体类")
@Document(indexName = "zy_masp_enterprise_intelligence_spider")
@Data
public class EsEnterpriseIntelligenceSpider extends EsBusinessObject {

    /**
     *
     */
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("企业情报标题")
    @JsonProperty("intelligence_title")
    @Field("intelligence_title")
    private String intelligenceTitle;

    @ApiModelProperty("企业情报内容")
    @JsonProperty("intelligence_content")
    @Field("intelligence_content")
    private String intelligenceContent;

    @ApiModelProperty("价格")
    @JsonProperty("price")
    @Field("price")
    private String price;

    @ApiModelProperty("成交量")
    @JsonProperty("turnover")
    @Field("turnover")
    private String turnover;

    @ApiModelProperty("数据来源")
    @JsonProperty("data_source")
    @Field("data_source")
    private String dataSource;

    @ApiModelProperty("发布时间")
    @JsonProperty("publish_time")
    @Field("publish_time")
    private String publishTime;

    @ApiModelProperty("采集时间")
    @JsonProperty("spider_time")
    @Field("spider_time")
    private String spiderTime;

    @ApiModelProperty("原文url")
    @JsonProperty("web_url")
    @Field("web_url")
    private String webUrl;

    @ApiModelProperty("关联线索")
    @JsonProperty("relation_clue")
    @Field("relation_clue")
    private String relationClue;

    @ApiModelProperty("关联app")
    @JsonProperty("relation_app")
    @Field("relation_app")
    private List<EsRelationApp> relationApp;

}
