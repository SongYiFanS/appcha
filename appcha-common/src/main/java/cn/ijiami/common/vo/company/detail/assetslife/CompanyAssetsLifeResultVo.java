package cn.ijiami.common.vo.company.detail.assetslife;

import cn.ijiami.common.vo.company.detail.common.CompanyDetailCommonVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author moxiaoning
 * @date 2025/2/25
 * @description$ 数字资产寿命模块返回对象
 */
@Data
@ApiModel(value = "CompanyAssetsLifeResultVo", description = "数字资产寿命模块返回对象")
public class CompanyAssetsLifeResultVo extends CompanyDetailCommonVo {

    @ApiModelProperty("基础资产寿命模块")
    private CompanyAssetsLifeVo baseInfo;

    @ApiModelProperty("左边资产寿命Top3模块")
    private List<CompanyAssetsLifeVo> leftTop3List;

    @ApiModelProperty("右边资产寿命排名模块")
    private List<CompanyAssetsLifeVo> rightRankList;

}
