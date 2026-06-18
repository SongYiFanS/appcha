package cn.ijiami.common.vo.company.detail;

import cn.ijiami.common.vo.company.detail.common.CompanyTableCommonVo;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 生态依赖度Vo对象
 *
 * @author moxiaoning
 * @date 2025/2/25
 */
@Data
@ApiModel(value = "CompanyDependenceVo", description = "生态依赖度Vo对象")
public class CompanyDependenceVo extends CompanyTableCommonVo {

    @ApiModelProperty("依赖数(个)")
    private Long dependenceCount;

    @ApiModelProperty("行业id")
    private String industryId;

}
