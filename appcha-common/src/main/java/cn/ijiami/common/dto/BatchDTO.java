package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 * 添加订单参数对象
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月21日 10:37:36
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "BatchDTO", description = "批量参数对象")
public class BatchDTO implements Serializable {
    /**
     * 业务ID集合
     */
    @ApiModelProperty("业务ID集合")
    @NotNull(message = "业务ID集合为空")
    private List<String> bizNos;

    @ApiModelProperty("用户id")
    @NotNull(message = "用户id为空")
    private Long userId;
}
