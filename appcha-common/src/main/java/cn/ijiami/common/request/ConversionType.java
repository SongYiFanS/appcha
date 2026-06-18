package cn.ijiami.common.request;

import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;

@Data
public class ConversionType implements Serializable {

    /**
     * logidUrl为带有&bd_vid=xxx的落地页url地址，只有在百度搜索广告里点击进入的落地页url，才会带有&bd_vid
     */
    private String logidUrl;

    /**
     * 转化类型，每次选择一个类型回传，模型可用的转化类型请以推广后台新建转化追踪披露的转化类型为准
     */
    private Integer newType;

    /**
     * 0代表安卓;1代表IOS;2代表其他
     */
    private Integer deviceType;

    /**
     * unix时间戳（精确到秒）
     */
    private Long convertTime;

}
