package cn.ijiami.common.dto.feedback;


import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@Data
public class CompanyFeedBackAddDto {
    //添加方式 0:企业名称 1:统一社会信用代码
    @NotNull(message = "添加方式不能为空")
    private Integer additionMethod;
    //企业信息(根据填写方式 可以是企业名称或者统一社会信用代码)
    @NotBlank(message = "企业名称或统一社会信用代码 不能为空")
    private String companyInformation;
    //邮箱地址
    @Pattern(regexp = "^$|^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "邮箱格式不正确")
    private String emailAddress;
    //联系电话
    @NotBlank(message = "联系电话不能为空")
    private String contactNumber;

}
