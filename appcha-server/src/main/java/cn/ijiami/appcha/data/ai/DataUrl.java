package cn.ijiami.appcha.data.ai;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collector;

/**
 * @author syf
 * @date 2026-5-22 16:37
 *
 * 数据url
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DataUrl {

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("应用查url")
    private String appChaUrl;
}
