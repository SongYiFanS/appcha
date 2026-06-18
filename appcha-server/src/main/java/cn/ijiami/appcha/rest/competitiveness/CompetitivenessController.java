package cn.ijiami.appcha.rest.competitiveness;

import cn.ijiami.appcha.service.ICompetitivenessService;
import cn.ijiami.common.dto.CompetitivenessDto;
import cn.ijiami.common.vo.company.detail.chart.CompanyCompetitivenessVo;
import cn.ijiami.common.vo.company.detail.chart.CompetitivenessVo;
import cn.ijiami.common.vo.company.detail.chart.InterpretationCompanyCompetitivenessVo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * @author syf
 * @date 2025-5-16 10:51
 */
@Api(tags = {"企业数字竞争力接口"})
@RestController
@RequestMapping("/common/competitiveness")
public class CompetitivenessController {

    @Autowired
    private ICompetitivenessService competitivenessService;

    /**
     * 企业
     *
     * @param competitivenessDto
     * @return 企业数字竞争力图表
     */
    @ApiOperation(value = "企业数字竞争力图表", notes = "企业数字竞争力图表")
    @PostMapping("/companyChart")
    public BaseResponse<List<CompanyCompetitivenessVo>> companyChart(@RequestBody CompetitivenessDto competitivenessDto) throws IOException {
        return BaseResponse.SUCCESS(competitivenessService.companyChart(competitivenessDto));
    }


    @ApiOperation(value = "企业数字竞争力图表新", notes = "企业数字竞争力图表新--增加ai解读")
    @PostMapping("/companyChart/interpretation")
    public BaseResponse<InterpretationCompanyCompetitivenessVo> interpretationCompanyChart(@RequestBody CompetitivenessDto competitivenessDto) throws IOException {
        return BaseResponse.SUCCESS(competitivenessService.interpretationCompanyChart(competitivenessDto));
    }


    /**
     * 应用用户增长速度图表
     *
     * @param competitivenessDto
     * @return 应用用户增长速度图表数据
     */
    @ApiOperation(value = "应用用户增长速度图表", notes = "应用用户增长速度图表")
    @PostMapping("/userAddSpeedChart")
    public BaseResponse<List<CompetitivenessVo>> userAddSpeedChart(@RequestBody CompetitivenessDto competitivenessDto) throws IOException {
        return BaseResponse.SUCCESS(competitivenessService.userAddSpeedChart(competitivenessDto));
    }

    /**
     * 应用市场份额图表
     *
     * @param competitivenessDto
     * @return 应用市场份额图表数据
     */
    @ApiOperation(value = "应用市场份额图表", notes = "应用市场份额图表")
    @PostMapping("/marketShareChart")
    public BaseResponse<List<CompetitivenessVo>> marketShareChart(@RequestBody CompetitivenessDto competitivenessDto) throws IOException {
        return BaseResponse.SUCCESS(competitivenessService.marketShareChart(competitivenessDto));
    }

    /**
     * 应用市场份额图表
     *
     * @param competitivenessDto
     * @return 应用数字资产生存力图表
     */
    @ApiOperation(value = "应用数字资产生存力图表", notes = "应用数字资产生存力图表")
    @PostMapping("/digitalAssetViability")
    public BaseResponse<List<CompetitivenessVo>> digitalAssetViability(@RequestBody CompetitivenessDto competitivenessDto) throws IOException {
        return BaseResponse.SUCCESS(competitivenessService.digitalAssetViability(competitivenessDto));
    }

}
