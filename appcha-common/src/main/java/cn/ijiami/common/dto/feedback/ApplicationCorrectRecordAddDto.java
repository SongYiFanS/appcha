package cn.ijiami.common.dto.feedback;


import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ApplicationCorrectRecordAddDto {

    @NotBlank(message = "应用不能为空")
    private String appId;
    @NotBlank(message = "应用名称不能为空")
    private String appName;
    @NotBlank(message = "内容不能为空")
    private String content;


}
