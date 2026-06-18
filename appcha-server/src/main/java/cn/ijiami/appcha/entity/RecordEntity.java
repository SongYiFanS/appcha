package cn.ijiami.appcha.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @description:
 * @Author: psx
 * @Date: 2021/1/19
 */
@ApiModel(value = "RecordEntity", description = "es中备案信息实体类")
public class RecordEntity {
    /**
     * 备案类型
     */
	@ApiModelProperty("备案类型1教育备案,2CCRC备案,3金融备案,4重庆网安备案")
    @JsonProperty("record_type")
    @Field("record_type")
    private String recordType;

    /**
     * 备案号
     */
	@ApiModelProperty("备案号")
    @JsonProperty("record_number")
    @Field("record_number")
    private String recordNumber;

    public String getRecordType() {
        return recordType;
    }

    public void setRecordType(String recordType) {
        this.recordType = recordType;
    }

    public String getRecordNumber() {
        return recordNumber;
    }

    public void setRecordNumber(String recordNumber) {
        this.recordNumber = recordNumber;
    }
}
