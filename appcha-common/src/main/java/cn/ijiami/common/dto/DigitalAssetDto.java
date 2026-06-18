package cn.ijiami.common.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class DigitalAssetDto {
    private int page=1;
    private int rows=10;
    //数字资产类型DigitalAssetTypeEnum
    @NotNull(message = "数字资产类型不能为空")
    private Integer digitalAssetType;
    //公司ID
    @NotBlank(message = "公司id不能为空")
    private String companyId;
}
