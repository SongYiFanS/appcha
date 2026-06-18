package cn.ijiami.common.vo.company.detail.chart;

import lombok.Data;

import java.util.List;

/**
 * @author syf
 * @date 2025-5-27 15:15
 */

@Data
public class InterpretationCompanyCompetitivenessVo {

    private String aiInterpretation;
    private List<CompanyCompetitivenessVo> companyCompetitivenessVos;

}
