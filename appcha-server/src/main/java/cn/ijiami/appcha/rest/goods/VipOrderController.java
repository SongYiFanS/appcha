package cn.ijiami.appcha.rest.goods;

import cn.ijiami.appcha.response.OrderPayDetail;
import cn.ijiami.appcha.service.IVipOrderService;
import cn.ijiami.common.dto.UserVipDTO;
import cn.ijiami.common.vo.OrderAddVo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * vip订单接口
 * @author dzy
 */
@Api(tags = {"vip订单接口"})
@RestController
@RequestMapping("/vipPay")
public class VipOrderController {

    @Autowired
    private IVipOrderService vipOrderService;

    @ApiOperation(value = "下单接口", notes = "下单接口")
    @PostMapping(value = "/create")
    public BaseResponse<OrderAddVo> create(@RequestBody @Valid UserVipDTO userVipDTO) {
        return vipOrderService.create(userVipDTO);
    }

    @ApiOperation(value = "支付状态查询", notes = "支付状态查询")
    @GetMapping(value = "/status/{bizOrderNo}")
    public BaseResponse<OrderPayDetail> queryStatus(@ApiParam("订单号") @PathVariable String bizOrderNo) {
        return vipOrderService.queryStatus(bizOrderNo);
    }
}
