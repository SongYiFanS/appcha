package cn.ijiami.common.vo;

import cn.ijiami.common.search.CategoryEntityInfo;
import cn.ijiami.common.search.CompanyEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class UserAppFollowQueryPageVo {
    @ApiModelProperty(name = "应用名称")
    private String appName;
    @ApiModelProperty(name = "应用LOGO")
    private String logoPath;
    @ApiModelProperty("运营主体")
    private List<CompanyEntity> businessCompanyList;
    @ApiModelProperty("所属分类")
    private List<CategoryEntityInfo> category;
    @ApiModelProperty(name = "所有渠道下载量")
    private String allChannelDownTotal;
    @ApiModelProperty(name = "异动次数")
    private int changeNumber;
    @ApiModelProperty(name = "未读异动次数")
    private int unreadChangeNumber;
    @ApiModelProperty(name = "应用ID")
    private String appId;
    @ApiModelProperty("用户关注应用id")
    private Long userAppFollowId;
}
