package cn.ijiami.appcha.rest.user;

import cn.ijiami.framework.common.response.BaseResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vip/")
public class VipMonthPriceController {

    @Value("${vip.month.price:199}")
    private Integer price;

    @GetMapping(value = "/price")
    public BaseResponse<Integer> getPrice(){
        return BaseResponse.SUCCESS(price);
    }
}
