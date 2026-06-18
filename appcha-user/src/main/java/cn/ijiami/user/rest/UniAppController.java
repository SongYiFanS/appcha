package cn.ijiami.user.rest;

import cn.ijiami.common.dto.push.UniAppCidDTO;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.service.IUniAppCidUserRelationService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/uni-app")
public class UniAppController {
    @Resource
    IUniAppCidUserRelationService iUniAppCidUserRelationService;

    //增加cid入库
    @ApiOperation(value = "cid保存", notes = "cid保存")
    @PostMapping(value = "/cid/store", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse cidStore(@RequestBody UniAppCidDTO uniAppCidDTO) {
        return iUniAppCidUserRelationService.sava(uniAppCidDTO);
    }

    @ApiOperation(value = "通过userId查询 cid列表", notes = "通过userId查询 cid列表")
    @GetMapping(value = "/cid-user/query")
    public BaseResponse<List<String>> queryCidByUser(@RequestParam("userId") Long userId, @RequestParam("messageType") Integer messageType) {
        return iUniAppCidUserRelationService.queryUidByUser(userId,messageType);
    }

}
