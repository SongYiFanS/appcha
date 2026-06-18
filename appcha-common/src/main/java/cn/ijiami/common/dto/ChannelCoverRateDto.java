package cn.ijiami.common.dto;

import cn.ijiami.common.search.OrderItem;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName ChannelCoverRateDto
 * @Description 渠道覆盖率请求参数
 * @Author dds
 * @Date 2025/5/15 15:35
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "ChannelCoverRateDto", description = "查询企业下应用的")
public class ChannelCoverRateDto {

    @ApiModelProperty("页数")
    private int page;

    @ApiModelProperty("本页大小")
    private int rows;

    @ApiModelProperty("企业id")
    private String companyId;

    @ApiModelProperty("设备类型 安卓 ios")
    private String appType;

    @ApiModelProperty("排序字段集合")
    private List<OrderItem> orderItemList;

    public Integer queryAppType() {
    	return Integer.parseInt(this.appType);
    }
}
