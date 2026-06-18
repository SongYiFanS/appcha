package cn.ijiami.openfeign;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RefreshScope
@FeignClient(value = "${ijiami-cloud-job-server-name:APPCHA-JOB-SERVER}")
public interface IJohCompanyOfflineApiFeign {

    String CONTEXT_PATH = "/appcha-job-server";

    String REQUEST_MAPPING = "/company-offline-task/v1";

    @ApiOperation(value = "企业离线任务（插队队列）", notes = "企业离线任务（插队队列）")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/queue-p/{companyId}", produces = MediaType.APPLICATION_JSON_VALUE)
    void offlinePriorityTaskByCompanyId(@PathVariable String companyId);

    @ApiOperation(value = "企业", notes = "企业离线任务（插队队列）")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/exposure_queue_jumping/{companyId}", produces = MediaType.APPLICATION_JSON_VALUE)
    void exposureQueueJumping(@PathVariable("companyId") String companyId);


    @ApiOperation(value = "获取ai需要的数据", notes = "获取ai需要的数据")
    @RequestMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/create_ai_report_task", method = RequestMethod.POST)
    void createAiTask(@RequestBody JSONObject dto);

    @ApiOperation(value = "生成ai报告相关的内容", notes = "生成ai报告相关的内容")
    @RequestMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/create_ai_report_content", method = RequestMethod.POST)
    void createAiContentTask(@RequestBody JSONObject dto);

    @RequestMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/create_enterprise_finish_after", method = RequestMethod.POST)
    void createEnterpriseFinishAfterTask(@RequestBody JSONObject dto);

    @RequestMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/create_exposure_task", method = RequestMethod.POST)
    void createExposureTask(@RequestBody JSONObject dto);
}
