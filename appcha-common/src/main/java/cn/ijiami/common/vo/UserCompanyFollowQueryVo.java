package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UserCompanyFollowQueryVo {
    @ApiModelProperty(name = "公司名称")
    private String companyName;
    @ApiModelProperty(name = "法人")
    private String legalPerson;
    @ApiModelProperty(name = "注册资金")
    private String registeredCapital;
    @ApiModelProperty(name = "数字运营分")
    private String digitalOperationsDivision;
    @ApiModelProperty(name = "异动次数")
    private int changeNumber;
    @ApiModelProperty(name = "未读异动次数")
    private int unreadChangeNumber;
    @ApiModelProperty(name = "公司ID")
    private String companyId;
    @ApiModelProperty("用户关注公司id")
    private Long userCompanyFollowId;
}
