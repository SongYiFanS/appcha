package cn.ijiami.common.vo.company.detail.common;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @author moxiaoning
 * @date 2025/2/25
 * @description$ 企业详情通用参数
 */
@Data
@ApiModel(value = "CompanyDetailCommonVo", description = "企业详情通用参数")
public class CompanyDetailCommonVo {

    private static DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX");
    private static DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @ApiModelProperty("数据更新时间")
    private String dataUpdateTime;

    public void setDataUpdateTime(String time) {
        OffsetDateTime utcTime;
        try {
            utcTime = OffsetDateTime.parse(time, inputFormatter);
        }catch (Exception e){
            utcTime = OffsetDateTime.now();
        }
        this.dataUpdateTime = utcTime.format(outputFormatter);
    }
}
