package cn.ijiami.common.dto.feedback;


import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UserOpinionAddDto {

    @NotBlank(message = "内容不能为空")
    private String feedbackContent;
    @NotBlank(message = "联系方式不能为空")
    private String contactNumber;

}
