package cn.ijiami.common.vo.company.detail;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class UnifiedMetricResponseVo {
    private String name;
    private String unit;
    private String id;
    private Double attr1;
    private BigDecimal attr2;
    private Double attr3;
    private String attr4;
}
