package cn.ijiami.common.vo.knowcompany;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-3-13 16:18
 */

@Data
@ApiModel(value = "AssetRegistrationVo", description = "资产备案Vo")
public class AssetRegistrationVo {

    @ApiModelProperty("金融备案资产数")
    private Long financialRecordAssetNumber;

    @ApiModelProperty("教育备案资产数")
    private Long educationRecordAssetNumber;

    @ApiModelProperty("CCRC备案资产数")
    private Long ccrcRecordAssetNumber;

}
