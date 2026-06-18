package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsFieldConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "AreaEntity", description = "es中app、apk的区域列表实体类")
public class AreaEntity {

    @ApiModelProperty("市区编码")
    @JsonProperty(EsFieldConstant.FIELD_PROVINCE_CODE)
    @Field(EsFieldConstant.FIELD_PROVINCE_CODE)
    private Integer provinceCode;

    @ApiModelProperty("市区名称")
    @JsonProperty(EsFieldConstant.FIELD_PROVINCE_NAME)
    @Field(EsFieldConstant.FIELD_PROVINCE_NAME)
    private String provinceName;

    @ApiModelProperty("城市编码")
    @JsonProperty(EsFieldConstant.FIELD_CITY_CODE)
    @Field(EsFieldConstant.FIELD_CITY_CODE)
    private Integer cityCode;

    @ApiModelProperty("城市名称")
    @JsonProperty(EsFieldConstant.FIELD_CITY_NAME)
    @Field(EsFieldConstant.FIELD_CITY_NAME)
    private String cityName;

    @ApiModelProperty("县编码")
    @JsonProperty(EsFieldConstant.FIELD_COUNTY_CODE)
    @Field(EsFieldConstant.FIELD_COUNTY_CODE)
    private Integer countyCode;

    @ApiModelProperty("县名称")
    @JsonProperty(EsFieldConstant.FIELD_COUNTY_NAME)
    @Field(EsFieldConstant.FIELD_COUNTY_NAME)
    private String countyName;

    @JsonProperty(EsFieldConstant.FIELD_ID)
    @Field(EsFieldConstant.FIELD_ID)
    private String id;

    @ApiModelProperty("名称集合")
    @JsonProperty(EsFieldConstant.FIELD_NAME_PATH)
    @Field(EsFieldConstant.FIELD_NAME_PATH)
    private String namePath;

    @ApiModelProperty("清洗类型 是否人工清洗(0-否,1-是)")
    @JsonProperty(EsFieldConstant.FIELD_CHANNEL_CLEAN_TYPE)
    @Field(EsFieldConstant.FIELD_CHANNEL_CLEAN_TYPE)
    private String cleanType;

    public String getCleanType() {
        return cleanType;
    }

    public void setCleanType(String cleanType) {
        this.cleanType = cleanType;
    }

    public Integer getProvinceCode() {
        return provinceCode;
    }

    public void setProvinceCode(Integer provinceCode) {
        this.provinceCode = provinceCode;
    }

    public String getProvinceName() {
        return provinceName;
    }

    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    public Integer getCityCode() {
        return cityCode;
    }

    public void setCityCode(Integer cityCode) {
        this.cityCode = cityCode;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public Integer getCountyCode() {
        return countyCode;
    }

    public void setCountyCode(Integer countyCode) {
        this.countyCode = countyCode;
    }

    public String getCountyName() {
        return countyName;
    }

    public void setCountyName(String countyName) {
        this.countyName = countyName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNamePath() {
        return namePath;
    }

    public void setNamePath(String namePath) {
        this.namePath = namePath;
    }
}
