package cn.ijiami.appcha.service;

import cn.ijiami.common.dto.DigitalAssetDto;
import cn.ijiami.common.vo.CompanyAppVo;
import cn.ijiami.common.vo.DigitalAssetCountVo;
import cn.zyn.framework.web.domain.PageListResult;

public interface IDigitalAssetService {
    PageListResult<CompanyAppVo> pageList(DigitalAssetDto digitalAssetDto) ;

    /**
     * 统计企业数字资产数量
     *
     * @param companyId 企业ID
     * @return 数字资产统计结果
     */
    DigitalAssetCountVo countAssets(String companyId);
}
