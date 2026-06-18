package cn.ijiami.appcha.rest.hotapp;

import cn.ijiami.appcha.service.hotapp.HotAppServer;
import cn.ijiami.common.dto.hotapp.HotAppDetailDto;
import cn.ijiami.common.dto.hotapp.HotAppDto;
import cn.ijiami.common.vo.CategoryTypeVo;
import cn.ijiami.common.vo.hotapp.HotAppVo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author syf
 * @date 2026-2-25 11:55
 */
@Api(tags = {"热门新应用"})
@RestController
@RequestMapping("/hotApp")
public class HotAppController {

    @Autowired
    private HotAppServer hotAppServer;


    @ApiOperation(value = "热门新应用列表", notes = "热门新应用列表")
    @PostMapping("/list")
    public BaseResponse<Map<Integer,List<HotAppVo>>> list(@RequestBody HotAppDto hotAppDto) throws IOException {
        return BaseResponse.SUCCESS(hotAppServer.list(hotAppDto));
    }

    @ApiOperation(value = "热门新应用列表--分类列表", notes = "热门新应用列表--分类列表")
    @PostMapping("/detail/list")
    public BaseResponse<List<HotAppVo>> detailList(@RequestBody HotAppDetailDto hotAppDetailDto) throws IOException {
        return BaseResponse.SUCCESS(hotAppServer.detailList(hotAppDetailDto));
    }

    @ApiOperation(value = "分类列表", notes = "分类列表")
    @GetMapping(value = "/categoryList")
    public BaseResponse<List<CategoryTypeVo>> categoryList(@RequestParam(value = "yearMonth") Integer yearMonth)  {
        return BaseResponse.SUCCESS(hotAppServer.categoryList(yearMonth));
    }


}
