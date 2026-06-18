package cn.ijiami.common.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CompanyDigitalOperationsDivisionVO {

    /**
     * 公司ID
     */
    private String companyId;


    /**
     * 数字运营分
     */
    private BigDecimal digitalOperationsDivisionScore;

    /**
     * 生命力指数
     */
    private BigDecimal vitalityIndex;

    /**
     * 扩张力指数
     */
    private BigDecimal expansionForceIndex;

    /**
     * 风险指数
     */
    private BigDecimal riskIndex;

    /**
     * 影响力指数
     */
    private BigDecimal influenceIndex;
    /**
     *竞争力指数
     */
    private BigDecimal competitivenessIndex;

    //export const transScore = (score) => {
    //  if(score == null || score == '--'){
    //    return 99
    //  }
    //  if (score >= 90) {
    //    return 1; // 优秀
    //  } else if (score >= 80) {
    //    return 2; // 良好
    //  } else if (score >= 60) {
    //    return 3; // 一般
    //  }
    //  return 4; // 较差
    //}
    /**
     * 等级
     */
    private String digitalOperationsDivisionLevel;
}
