package cn.ijiami.appcha.rest.tencent;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

/**
 * @author syf
 * @date 2025-12-1 10:56
 */

@RestController
@RequestMapping("/ads")
@Api(value = "/ads", tags = "腾讯")
public class TencentController {

    private static final Logger LOG = LoggerFactory.getLogger(TencentController.class);

    @ApiOperation(value = "腾讯广告回调接口", notes = "腾讯广告回调接口")
    @RequestMapping(value = "/callback", method = RequestMethod.GET)
    @ResponseBody
    public void callback( @RequestParam("clickID") String clickID,
                             @RequestParam("clickTime")Long clickTime,
                             @RequestParam("accountIdD")String accountIdD,
                             @RequestParam(value = "callback", required = false) String callback,
                          @RequestParam(value = "request_id", required = false) String request_id,
                          @RequestParam(value = "impression_id", required = false) String impression_id,
                          @RequestParam(value = "wechat_openid", required = false) String wechat_openid) {
        LOG.info("腾讯--clickID：{}",clickID);
        LOG.info("腾讯--clickTime：{}",clickTime);
        LOG.info("腾讯--accountIdD：{}",accountIdD);
        LOG.info("腾讯--callback：{}",callback);
        LOG.info("腾讯--request_id：{}",request_id);
        LOG.info("腾讯--impression_id：{}",impression_id);
        LOG.info("腾讯--wechat_openid：{}",wechat_openid);

    }


}
