package cn.ijiami.appcha.rest.data.operation;

import cn.ijiami.appcha.service.DataOperationService;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author syf
 * @date 2025-11-12 14:25
 *
 * 运营需求  例：增加入口埋点
 *
 */
@Api(tags = {"数据运营需求接口"})
@RestController
@RequestMapping("/data/operation")
public class DataOperationController {

    @Autowired
    private DataOperationService dataOperationService;

    @ApiOperation(value = "统计应用查APP下载量", notes = "统计应用查APP下载量")
    @GetMapping("/recordDownload/{channelId}")
    public BaseResponse<Boolean> recordDownload(@PathVariable("channelId") String channelId) {
        return BaseResponse.SUCCESS(dataOperationService.recordDownload(channelId));
    }


}
