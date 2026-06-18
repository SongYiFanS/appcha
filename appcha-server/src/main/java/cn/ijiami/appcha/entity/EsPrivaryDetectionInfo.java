package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsPrivaryDetectionConstant;
import cn.zyn.framework.es.domain.EsBusinessObject;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;

import java.util.List;

/**
 * @author zhaibo
 */
@ApiModel(value = "ESPrivaryDetectionInfo", description = "es中隐私检测结果实体类")
@Document(indexName = EsPrivaryDetectionConstant.INDEX_NAME)
public class EsPrivaryDetectionInfo extends EsBusinessObject {


    @ApiModelProperty("SDK信息集合")
    @Field(EsPrivaryDetectionConstant.FIELD_SDK_INFO)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_SDK_INFO)
    private List<SdkInfo> sdkInfo;


    public List<SdkInfo> getSdkInfo() {
        return sdkInfo;
    }

    public void setSdkInfo(List<SdkInfo> sdkInfo) {
        this.sdkInfo = sdkInfo;
    }
    
    
}
