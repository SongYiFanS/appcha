package cn.ijiami.appcha.service.edvi;

import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.vo.company.detail.assetslife.CompanyAssetsLifeResultVo;

/**
 * edvi 数字资产寿命
 *
 * @author moxiaoning
 * @date 2025/2/26
 */
public interface IEdviAssetsLifeService {

    /**
     * 资产寿命信息
     *
     * @param companyDetailDto
     * @return cn.ijiami.common.vo.company.detail.assetslife.CompanyAssetsLifeResultVo
     * @author mxn
     * @date 9:40 2025/2/28
     **/
    CompanyAssetsLifeResultVo getAssetsLifeInfo(CompanyDetailDto companyDetailDto) throws Exception;

}
