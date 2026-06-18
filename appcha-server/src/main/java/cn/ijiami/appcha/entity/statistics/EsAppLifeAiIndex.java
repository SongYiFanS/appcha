package cn.ijiami.appcha.entity.statistics;

import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.ijiami.appcha.entity.CompanyEntity;
import cn.ijiami.appcha.entity.EconomyIndustryEntity;
import cn.zyn.framework.es.domain.EsBusinessObject;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

/*** @ClassName EsAppLifeAiIndex
 * @Description 存储ai相关的数据
 * @Author dds
 * @Date 2025/8/8 15:39
 */
@Accessors(chain = true)
@ToString
@Data
@ApiModel(value = "EsAppLifeAiIndex", description = "es中app的指标实体类")
@Document(indexName = EsAppInfoConstant.FILED_APP_AI_LIFE_INDEX)
public class EsAppLifeAiIndex extends EsBusinessObject {
    @ApiModelProperty("应用名称")
    @JsonProperty("name")
    @Field(value = "name")
    private String name;

    @ApiModelProperty("应用类型(1-Android 2- iOS 3-公众号 4-小程序)")
    @JsonProperty("app_type")
    @Field(value = "app_type")
    private String appType;

    @ApiModelProperty("新行业")
    @JsonProperty("economy_industry_info")
    @Field(value = "economy_industry_info",type = FieldType.Object)
    private EconomyIndustryEntity economyIndustryInfo;

    @ApiModelProperty("运营主体id")
    @JsonProperty(EsAppInfoConstant.FIELD_BUSSINESS_SUBJECT_ID)
    @Field(value = EsAppInfoConstant.FIELD_BUSSINESS_SUBJECT_ID,type = FieldType.Nested)
    private List<CompanyEntity> bussinessSubjectId;

    @ApiModelProperty("开发主体id")
    @JsonProperty(EsAppInfoConstant.FIELD_DEVELOP_SUBJECT_ID)
    @Field(value = EsAppInfoConstant.FIELD_DEVELOP_SUBJECT_ID,type = FieldType.Nested)
    private List<CompanyEntity> developSubjectId;

    @ApiModelProperty("用户规模")
    @JsonProperty(EsAppInfoConstant.USER_SCALE)
    @Field(value = EsAppInfoConstant.USER_SCALE,type = FieldType.Long)
    private Long userScale;

    @ApiModelProperty("市场份额")
    @JsonProperty(EsAppInfoConstant.MARKET_SHARE)
    @Field(value = EsAppInfoConstant.MARKET_SHARE,type = FieldType.Double)
    private Double marketShare;

    @ApiModelProperty("市场竞争力")
    @JsonProperty(EsAppInfoConstant.FIELD_COMPETITIVENESS)
    @Field(value = EsAppInfoConstant.FIELD_COMPETITIVENESS,type = FieldType.Double)
    private Double competitiveness;

    // 数字资产影响力
    @ApiModelProperty("数字资产影响力")
    @JsonProperty(EsAppInfoConstant.FIELD_POPULARITY)
    @Field(value = EsAppInfoConstant.FIELD_POPULARITY,type = FieldType.Long)
    private Long popularity;

    // 用户口碑
    @ApiModelProperty("用户口碑")
    @JsonProperty(EsAppInfoConstant.FIELD_APP_KOUWEI)
    @Field(value = EsAppInfoConstant.FIELD_APP_KOUWEI,type = FieldType.Double)
    private Double appKouwei;

    // 用户增长速度
    @ApiModelProperty("用户增长速度")
    @JsonProperty(EsAppInfoConstant.FIELD_USER_GROWTH_SPEED)
    @Field(value = EsAppInfoConstant.FIELD_USER_GROWTH_SPEED,type = FieldType.Double)
    private Double userGrowthSpeed;


}
