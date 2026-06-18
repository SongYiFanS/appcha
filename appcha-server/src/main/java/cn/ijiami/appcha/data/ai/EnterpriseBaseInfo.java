package cn.ijiami.appcha.data.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName EnterpriseBaseInfo
 * @Description ai中企业的基本信息
 * @Author dds
 * @Date 2025/8/27 14:33
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EnterpriseBaseInfo {

    /**
     * 企业注册法人
     */
    private String legalPerson;

    /**
     * 企业注册时间
     */
    private String registrationDate;

    /**
     * 企业注册资本
     */
    private String registrationCapital;

    /**
     * 企业名称
     */
    private String enterpriseName;

    /**
     * 行业内的企业，注册资本均值
     */
    private String registrationCapitalAvg;

    /**
     * 企业性质
     */
    private String enterpriseNature;
}
