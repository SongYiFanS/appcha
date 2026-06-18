package cn.ijiami.common.dto.feedback;


import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ApplicationFeedBackAddDto {

    @NotBlank(message = "应用名称不能为空")
    private String applicationName;
    //渠道类型 1:android 2:ios
    @NotNull(message = "渠道类型不能为空")
    private Integer channelType;
    //渠道ID
    private String channelId;
    private String channelName;
    //添加方式 0:应用名称 1:应用包名 2:appId
    @NotNull(message = "添加方式不能为空")
    private Integer addType;
    //邮箱地址
    private String emailAddress;
    //联系电话
    @NotBlank(message = "联系电话不能为空")
    private String contactNumber;

}
